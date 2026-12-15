package com.movieticket.order;

import com.movieticket.common.PageResponse;
import com.movieticket.common.PageValidator;
import com.movieticket.common.exception.ApiException;
import com.movieticket.hall.Hall;
import com.movieticket.movie.Movie;
import com.movieticket.order.dto.CreateOrderRequest;
import com.movieticket.order.dto.OrderResponse;
import com.movieticket.showtime.Showtime;
import com.movieticket.showtime.ShowtimeRepository;
import com.movieticket.showtime.ShowtimeStatus;
import com.movieticket.user.User;
import com.movieticket.user.UserRepository;
import jakarta.persistence.criteria.Join;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class OrderService {

    private static final DateTimeFormatter ORDER_NO_TIME =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final List<OrderStatus> ACTIVE_ORDER_STATUSES =
            List.of(OrderStatus.PENDING_PAYMENT, OrderStatus.PAID);

    private final OrderRepository orderRepository;
    private final OrderSeatRepository orderSeatRepository;
    private final ShowtimeRepository showtimeRepository;
    private final UserRepository userRepository;

    public OrderService(
            OrderRepository orderRepository,
            OrderSeatRepository orderSeatRepository,
            ShowtimeRepository showtimeRepository,
            UserRepository userRepository
    ) {
        this.orderRepository = orderRepository;
        this.orderSeatRepository = orderSeatRepository;
        this.showtimeRepository = showtimeRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> listMyOrders(
            String username,
            OrderStatus status,
            int page,
            int pageSize
    ) {
        PageValidator.validate(page, pageSize);
        User user = currentUser(username);
        Pageable pageable = pageRequest(page, pageSize);
        Page<Order> orders = status == null
                ? orderRepository.findByUser_Id(user.getId(), pageable)
                : orderRepository.findByUser_IdAndStatus(user.getId(), status, pageable);
        return mapPage(orders);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> listAllOrders(
            OrderStatus status,
            String keyword,
            int page,
            int pageSize
    ) {
        PageValidator.validate(page, pageSize);
        String normalizedKeyword = normalizeKeyword(keyword);
        Specification<Order> specification = (root, query, cb) -> cb.conjunction();
        if (status != null) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(root.get("status"), status));
        }
        if (normalizedKeyword != null) {
            String pattern = likePattern(normalizedKeyword.toLowerCase(Locale.ROOT));
            specification = specification.and((root, query, cb) -> {
                Join<Order, User> userJoin = root.join("user");
                Join<Order, Showtime> showtimeJoin = root.join("showtime");
                Join<Showtime, Movie> movieJoin = showtimeJoin.join("movie");
                return cb.or(
                        cb.like(cb.lower(root.<String>get("orderNo")), pattern, '\\'),
                        cb.like(cb.lower(userJoin.<String>get("username")), pattern, '\\'),
                        cb.like(cb.lower(userJoin.<String>get("nickname")), pattern, '\\'),
                        cb.like(cb.lower(movieJoin.<String>get("title")), pattern, '\\')
                );
            });
        }
        Pageable pageable = pageRequest(page, pageSize);
        Page<Order> orders = orderRepository.findAll(specification, pageable);
        return mapPage(orders);
    }

    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(String username, Long id) {
        Order order = orderRepository.findDetailById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "订单不存在"));
        ensureOwner(order, currentUser(username));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderForAdmin(Long id) {
        Order order = orderRepository.findDetailById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "订单不存在"));
        return toResponse(order);
    }

    @Transactional
    public OrderResponse createOrder(String username, CreateOrderRequest request) {
        User user = currentUser(username);
        Showtime showtime = showtimeRepository.findById(request.showtimeId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "场次不存在"));
        if (showtime.getStatus() != ShowtimeStatus.ON_SALE) {
            throw new ApiException(HttpStatus.CONFLICT, "该场次当前不可售");
        }
        if (!showtime.getStartTime().isAfter(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.CONFLICT, "该场次已过期，无法下单");
        }
        if (request.seats() == null || request.seats().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "请选择座位");
        }

        Hall hall = showtime.getHall();
        List<SeatKey> requestedSeats = request.seats().stream()
                .map(seat -> new SeatKey(seat.rowNo(), seat.colNo()))
                .sorted()
                .toList();
        if (requestedSeats.size() != new HashSet<>(requestedSeats).size()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "所选座位不能重复");
        }
        for (SeatKey seat : requestedSeats) {
            if (seat.rowNo() > hall.getRowCount() || seat.colNo() > hall.getColumnCount()) {
                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "座位 " + seat.label() + " 不存在，请重新选择"
                );
            }
        }

        Map<SeatKey, SeatStatus> occupiedSeats = loadOccupiedSeats(showtime.getId());
        String conflictDetails = requestedSeats.stream()
                .filter(occupiedSeats::containsKey)
                .map(seat -> {
                    SeatStatus status = occupiedSeats.get(seat);
                    return seat.label() + (status == SeatStatus.LOCKED ? "（已锁定）" : "（已售出）");
                })
                .collect(Collectors.joining("、"));
        if (!conflictDetails.isEmpty()) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "座位不可选：" + conflictDetails + "，请重新选择"
            );
        }

        BigDecimal price = normalizePrice(showtime.getPrice());
        BigDecimal totalAmount = price
                .multiply(BigDecimal.valueOf(requestedSeats.size()))
                .setScale(2, RoundingMode.HALF_UP);
        String orderNo = generateOrderNo();

        try {
            Order savedOrder = orderRepository.saveAndFlush(
                    new Order(orderNo, user, showtime, totalAmount)
            );
            List<OrderSeat> orderSeats = requestedSeats.stream()
                    .map(seat -> new OrderSeat(
                            savedOrder,
                            showtime,
                            seat.rowNo(),
                            seat.colNo(),
                            price
                    ))
                    .toList();
            List<OrderSeat> savedSeats = orderSeatRepository.saveAllAndFlush(orderSeats);
            return OrderResponse.from(savedOrder, savedSeats);
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "所选座位刚被其他用户占用，请刷新座位图后重新选择"
            );
        }
    }

    @Transactional
    public OrderResponse payOrder(String username, Long id) {
        Order order = lockOrder(id);
        ensureOwner(order, currentUser(username));
        if (order.getStatus() == OrderStatus.PAID) {
            throw new ApiException(HttpStatus.CONFLICT, "订单已支付，请勿重复支付");
        }
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ApiException(HttpStatus.CONFLICT, "当前订单状态不可支付");
        }

        order.markPaid(generatePickupCode(), LocalDateTime.now());
        orderRepository.saveAndFlush(order);
        return toResponse(order);
    }

    @Transactional
    public OrderResponse cancelOrder(String username, Long id) {
        Order order = lockOrder(id);
        ensureOwner(order, currentUser(username));
        if (order.getStatus() == OrderStatus.PAID) {
            throw new ApiException(HttpStatus.CONFLICT, "已支付订单不可取消，如需退款请使用退款功能");
        }
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ApiException(HttpStatus.CONFLICT, "当前订单状态不可取消");
        }

        List<OrderSeat> seats = releaseSeats(id);
        order.markCancelled();
        orderRepository.saveAndFlush(order);
        return OrderResponse.from(order, seats);
    }

    @Transactional
    public OrderResponse refundOrder(String username, Long id) {
        Order order = lockOrder(id);
        ensureOwner(order, currentUser(username));
        if (order.getStatus() == OrderStatus.REFUNDED) {
            throw new ApiException(HttpStatus.CONFLICT, "订单已退款，请勿重复操作");
        }
        if (order.getStatus() == OrderStatus.PENDING_PAYMENT) {
            throw new ApiException(HttpStatus.CONFLICT, "未支付订单无需退款，可直接取消");
        }
        if (order.getStatus() != OrderStatus.PAID) {
            throw new ApiException(HttpStatus.CONFLICT, "当前订单状态不可退款");
        }

        LocalDateTime now = LocalDateTime.now();
        List<OrderSeat> seats = releaseSeats(id);
        order.markRefunded(now);
        orderRepository.saveAndFlush(order);
        return OrderResponse.from(order, seats);
    }

    private Order lockOrder(Long id) {
        return orderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "订单不存在"));
    }

    private User currentUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "登录用户不存在"));
    }

    private void ensureOwner(Order order, User currentUser) {
        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "无权限操作该订单");
        }
    }

    private List<OrderSeat> releaseSeats(Long orderId) {
        List<OrderSeat> seats = orderSeatRepository.findByOrder_IdOrderByRowNoAscColNoAsc(orderId);
        for (OrderSeat seat : seats) {
            if (seat.getOccupancyKey() != null) {
                seat.release();
            }
        }
        return orderSeatRepository.saveAllAndFlush(seats);
    }

    private OrderResponse toResponse(Order order) {
        List<OrderSeat> seats =
                orderSeatRepository.findByOrder_IdOrderByRowNoAscColNoAsc(order.getId());
        return OrderResponse.from(order, seats);
    }

    private Pageable pageRequest(int page, int pageSize) {
        return PageRequest.of(
                page - 1,
                pageSize,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))
        );
    }

    private PageResponse<OrderResponse> mapPage(Page<Order> orders) {
        List<Long> orderIds = orders.getContent().stream().map(Order::getId).toList();
        Map<Long, List<OrderSeat>> seatsByOrder = orderIds.isEmpty()
                ? Map.of()
                : orderSeatRepository.findByOrderIdsWithOrder(orderIds).stream()
                        .collect(Collectors.groupingBy(seat -> seat.getOrder().getId()));
        Page<OrderResponse> responsePage = orders.map(order -> OrderResponse.from(
                order,
                seatsByOrder.getOrDefault(order.getId(), List.of())
        ));
        return PageResponse.of(responsePage);
    }

    private Map<SeatKey, SeatStatus> loadOccupiedSeats(Long showtimeId) {
        Map<SeatKey, SeatStatus> occupiedSeats = new HashMap<>();
        for (OrderSeat orderSeat : orderSeatRepository.findActiveByShowtimeId(
                showtimeId,
                ACTIVE_ORDER_STATUSES
        )) {
            SeatStatus status = orderSeat.getOrder().getStatus() == OrderStatus.PENDING_PAYMENT
                    ? SeatStatus.LOCKED
                    : SeatStatus.SOLD;
            occupiedSeats.put(new SeatKey(orderSeat.getRowNo(), orderSeat.getColNo()), status);
        }
        return occupiedSeats;
    }

    private String generateOrderNo() {
        for (int attempt = 0; attempt < 10; attempt++) {
            String candidate = "MT"
                    + LocalDateTime.now().format(ORDER_NO_TIME)
                    + String.format("%06d", RANDOM.nextInt(1_000_000));
            if (!orderRepository.existsByOrderNo(candidate)) {
                return candidate;
            }
        }
        throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "订单号生成失败，请稍后重试");
    }

    private String generatePickupCode() {
        for (int attempt = 0; attempt < 10; attempt++) {
            String candidate = String.format(
                    "%06d%06d",
                    RANDOM.nextInt(1_000_000),
                    RANDOM.nextInt(1_000_000)
            );
            if (!orderRepository.existsByPickupCode(candidate)) {
                return candidate;
            }
        }
        throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "取票码生成失败，请稍后重试");
    }

    private BigDecimal normalizePrice(BigDecimal price) {
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    private String normalizeKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return null;
        }
        String trimmed = keyword.trim();
        if (trimmed.length() > 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "搜索关键字不能超过 100 个字符");
        }
        return trimmed;
    }

    private String likePattern(String value) {
        String escaped = value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
