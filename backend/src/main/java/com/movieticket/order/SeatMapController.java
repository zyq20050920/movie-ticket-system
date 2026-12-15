package com.movieticket.order;

import com.movieticket.common.ApiResponse;
import com.movieticket.order.dto.SeatMapResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/showtimes")
public class SeatMapController {

    private final SeatMapService seatMapService;

    public SeatMapController(SeatMapService seatMapService) {
        this.seatMapService = seatMapService;
    }

    @GetMapping("/{showtimeId}/seats")
    public ApiResponse<SeatMapResponse> seatMap(@PathVariable Long showtimeId) {
        return ApiResponse.ok(seatMapService.getSeatMap(showtimeId));
    }
}
