package com.movieticket.order;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderSeatRepository extends JpaRepository<OrderSeat, Long> {

    List<OrderSeat> findByOrder_IdOrderByRowNoAscColNoAsc(Long orderId);

    @Query("""
            select os
            from OrderSeat os
            join fetch os.order o
            where o.id in :orderIds
            order by os.rowNo, os.colNo
            """)
    List<OrderSeat> findByOrderIdsWithOrder(@Param("orderIds") Collection<Long> orderIds);

    @Query("""
            select os
            from OrderSeat os
            join fetch os.order o
            where os.showtime.id = :showtimeId
              and os.occupancyKey is not null
              and o.status in :statuses
            """)
    List<OrderSeat> findActiveByShowtimeId(
            @Param("showtimeId") Long showtimeId,
            @Param("statuses") Collection<OrderStatus> statuses
    );
}
