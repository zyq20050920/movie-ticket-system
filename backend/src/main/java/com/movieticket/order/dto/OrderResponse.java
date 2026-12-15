package com.movieticket.order.dto;

import com.movieticket.hall.Hall;
import com.movieticket.hall.HallType;
import com.movieticket.movie.Movie;
import com.movieticket.order.Order;
import com.movieticket.order.OrderSeat;
import com.movieticket.order.OrderStatus;
import com.movieticket.showtime.Showtime;
import com.movieticket.user.User;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNo,
        OrderStatus status,
        Long userId,
        String username,
        String nickname,
        Long showtimeId,
        Long movieId,
        String movieTitle,
        String moviePosterUrl,
        Long hallId,
        String hallName,
        HallType hallType,
        LocalDateTime startTime,
        LocalDateTime endTime,
        List<OrderSeatResponse> seats,
        int seatCount,
        BigDecimal totalAmount,
        String pickupCode,
        LocalDateTime createdAt,
        LocalDateTime paidAt,
        LocalDateTime refundedAt
) {

    public static OrderResponse from(Order order, List<OrderSeat> seats) {
        Showtime showtime = order.getShowtime();
        Movie movie = showtime.getMovie();
        Hall hall = showtime.getHall();
        User user = order.getUser();
        List<OrderSeatResponse> seatResponses = seats.stream()
                .map(OrderSeatResponse::from)
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getOrderNo(),
                order.getStatus(),
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                showtime.getId(),
                movie.getId(),
                movie.getTitle(),
                movie.getPosterUrl(),
                hall.getId(),
                hall.getName(),
                hall.getType(),
                showtime.getStartTime(),
                showtime.getEndTime(),
                seatResponses,
                seatResponses.size(),
                order.getTotalAmount(),
                order.getPickupCode(),
                order.getCreatedAt(),
                order.getPaidAt(),
                order.getRefundedAt()
        );
    }
}
