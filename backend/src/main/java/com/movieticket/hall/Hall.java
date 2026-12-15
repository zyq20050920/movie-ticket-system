package com.movieticket.hall;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "halls")
public class Hall {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HallType type;

    @Column(name = "row_count", nullable = false)
    private Integer rowCount;

    @Column(name = "column_count", nullable = false)
    private Integer columnCount;

    protected Hall() {
    }

    public Hall(String name, HallType type, Integer rowCount, Integer columnCount) {
        update(name, type, rowCount, columnCount);
    }

    public void update(String name, HallType type, Integer rowCount, Integer columnCount) {
        this.name = name;
        this.type = type;
        this.rowCount = rowCount;
        this.columnCount = columnCount;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public HallType getType() {
        return type;
    }

    public Integer getRowCount() {
        return rowCount;
    }

    public Integer getColumnCount() {
        return columnCount;
    }
}
