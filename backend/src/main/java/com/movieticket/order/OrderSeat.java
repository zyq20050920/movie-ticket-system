package com.movieticket.order;

import com.movieticket.showtime.Showtime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "order_seats")
public class OrderSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "showtime_id", nullable = false)
    private Showtime showtime;

    @Column(name = "row_no", nullable = false)
    private Integer rowNo;

    @Column(name = "col_no", nullable = false)
    private Integer colNo;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal price;

    @Column(name = "occupancy_key", length = 64)
    private String occupancyKey;

    protected OrderSeat() {
    }

    public OrderSeat(Order order, Showtime showtime, Integer rowNo, Integer colNo, BigDecimal price) {
        this.order = order;
        this.showtime = showtime;
        this.rowNo = rowNo;
        this.colNo = colNo;
        this.price = price;
        this.occupancyKey = seatOccupancyKey(showtime.getId(), rowNo, colNo);
    }

    public void release() {
        this.occupancyKey = null;
    }

    public Long getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public Showtime getShowtime() {
        return showtime;
    }

    public Integer getRowNo() {
        return rowNo;
    }

    public Integer getColNo() {
        return colNo;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getOccupancyKey() {
        return occupancyKey;
    }

    public static String seatOccupancyKey(Long showtimeId, Integer rowNo, Integer colNo) {
        return showtimeId + ":" + rowNo + ":" + colNo;
    }
}
