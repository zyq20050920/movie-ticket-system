package com.movieticket.order;

import com.movieticket.common.exception.ApiException;
import com.movieticket.hall.Hall;
import com.movieticket.movie.Movie;
import com.movieticket.order.dto.SeatMapResponse;
import com.movieticket.order.dto.SeatStateResponse;
import com.movieticket.showtime.Showtime;
import com.movieticket.showtime.ShowtimeRepository;
import com.movieticket.showtime.ShowtimeStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeatMapService {

    private static final List<OrderStatus> ACTIVE_ORDER_STATUSES =
            List.of(OrderStatus.PENDING_PAYMENT, OrderStatus.PAID);

    private final ShowtimeRepository showtimeRepository;
    private final OrderSeatRepository orderSeatRepository;

    public SeatMapService(
            ShowtimeRepository showtimeRepository,
            OrderSeatRepository orderSeatRepository
    ) {
        this.showtimeRepository = showtimeRepository;
        this.orderSeatRepository = orderSeatRepository;
    }

    @Transactional(readOnly = true)
    public SeatMapResponse getSeatMap(Long showtimeId) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "场次不存在"));
        Movie movie = showtime.getMovie();
        Hall hall = showtime.getHall();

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

        List<SeatStateResponse> seats = new ArrayList<>(hall.getRowCount() * hall.getColumnCount());
        for (int rowNo = 1; rowNo <= hall.getRowCount(); rowNo++) {
            for (int colNo = 1; colNo <= hall.getColumnCount(); colNo++) {
                SeatStatus status = occupiedSeats.getOrDefault(
                        new SeatKey(rowNo, colNo),
                        SeatStatus.AVAILABLE
                );
                seats.add(new SeatStateResponse(rowNo, colNo, status));
            }
        }

        boolean saleOpen = showtime.getStatus() == ShowtimeStatus.ON_SALE
                && showtime.getStartTime().isAfter(LocalDateTime.now());

        return new SeatMapResponse(
                showtime.getId(),
                movie.getId(),
                movie.getTitle(),
                movie.getPosterUrl(),
                hall.getId(),
                hall.getName(),
                hall.getType(),
                showtime.getStartTime(),
                showtime.getEndTime(),
                showtime.getPrice(),
                hall.getRowCount(),
                hall.getColumnCount(),
                saleOpen,
                seats
        );
    }
}
