package com.movieticket.admin.dto;

import java.math.BigDecimal;
import java.util.List;

public record AdminStatsResponse(
        long movieCount,
        long hallCount,
        long showtimeCount,
        long issuedTicketCount,
        long paidOrderCount,
        BigDecimal boxOfficeRevenue,
        long pendingPaymentOrderCount,
        long cancelledOrderCount,
        long refundedOrderCount,
        List<MovieBoxOfficeResponse> movieBoxOffice
) {
}
