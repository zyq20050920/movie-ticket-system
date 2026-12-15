package com.movieticket.admin;

import com.movieticket.admin.dto.AdminStatsResponse;
import com.movieticket.admin.dto.MovieBoxOfficeResponse;
import com.movieticket.hall.HallRepository;
import com.movieticket.movie.Movie;
import com.movieticket.movie.MovieRepository;
import com.movieticket.order.Order;
import com.movieticket.order.OrderRepository;
import com.movieticket.order.OrderSeatRepository;
import com.movieticket.order.OrderStatus;
import com.movieticket.showtime.ShowtimeRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminStatsService {

    private final MovieRepository movieRepository;
    private final HallRepository hallRepository;
    private final ShowtimeRepository showtimeRepository;
    private final OrderRepository orderRepository;
    private final OrderSeatRepository orderSeatRepository;

    public AdminStatsService(
            MovieRepository movieRepository,
            HallRepository hallRepository,
            ShowtimeRepository showtimeRepository,
            OrderRepository orderRepository,
            OrderSeatRepository orderSeatRepository
    ) {
        this.movieRepository = movieRepository;
        this.hallRepository = hallRepository;
        this.showtimeRepository = showtimeRepository;
        this.orderRepository = orderRepository;
        this.orderSeatRepository = orderSeatRepository;
    }

    @Transactional(readOnly = true)
    public AdminStatsResponse getStats() {
        List<Order> paidOrders = orderRepository.findOrdersWithMovieByStatus(OrderStatus.PAID);
        List<Long> paidOrderIds = paidOrders.stream().map(Order::getId).toList();
        Map<Long, Long> ticketCountsByOrder = paidOrderIds.isEmpty()
                ? Map.of()
                : orderSeatRepository.findByOrderIdsWithOrder(paidOrderIds).stream()
                        .collect(Collectors.groupingBy(
                                seat -> seat.getOrder().getId(),
                                Collectors.counting()
                        ));
        long issuedTicketCount = ticketCountsByOrder.values().stream()
                .mapToLong(Long::longValue)
                .sum();
        BigDecimal boxOfficeRevenue = paidOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        Map<Long, MovieAggregate> aggregates = new LinkedHashMap<>();
        for (Order order : paidOrders) {
            Movie movie = order.getShowtime().getMovie();
            MovieAggregate aggregate = aggregates.computeIfAbsent(
                    movie.getId(),
                    id -> new MovieAggregate(id, movie.getTitle())
            );
            aggregate.orderCount += 1;
            aggregate.ticketCount += ticketCountsByOrder.getOrDefault(order.getId(), 0L);
            aggregate.revenue = aggregate.revenue.add(order.getTotalAmount());
        }

        List<MovieBoxOfficeResponse> movieBoxOffice = aggregates.values().stream()
                .sorted(Comparator.comparing((MovieAggregate aggregate) -> aggregate.revenue)
                        .reversed()
                        .thenComparing(aggregate -> aggregate.movieId))
                .map(aggregate -> new MovieBoxOfficeResponse(
                        aggregate.movieId,
                        aggregate.movieTitle,
                        aggregate.orderCount,
                        aggregate.ticketCount,
                        aggregate.revenue.setScale(2, RoundingMode.HALF_UP)
                ))
                .toList();

        return new AdminStatsResponse(
                movieRepository.count(),
                hallRepository.count(),
                showtimeRepository.count(),
                issuedTicketCount,
                paidOrders.size(),
                boxOfficeRevenue,
                orderRepository.countByStatus(OrderStatus.PENDING_PAYMENT),
                orderRepository.countByStatus(OrderStatus.CANCELLED),
                orderRepository.countByStatus(OrderStatus.REFUNDED),
                movieBoxOffice
        );
    }

    private static final class MovieAggregate {

        private final Long movieId;
        private final String movieTitle;
        private long orderCount;
        private long ticketCount;
        private BigDecimal revenue = BigDecimal.ZERO;

        private MovieAggregate(Long movieId, String movieTitle) {
            this.movieId = movieId;
            this.movieTitle = movieTitle;
        }
    }
}
