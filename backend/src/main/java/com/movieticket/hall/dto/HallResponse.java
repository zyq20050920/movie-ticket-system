package com.movieticket.hall.dto;

import com.movieticket.hall.Hall;
import com.movieticket.hall.HallType;

public record HallResponse(
        Long id,
        String name,
        HallType type,
        Integer rowCount,
        Integer columnCount
) {

    public static HallResponse from(Hall hall) {
        return new HallResponse(
                hall.getId(),
                hall.getName(),
                hall.getType(),
                hall.getRowCount(),
                hall.getColumnCount()
        );
    }
}
