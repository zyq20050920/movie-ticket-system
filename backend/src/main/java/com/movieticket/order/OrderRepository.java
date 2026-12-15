package com.movieticket.order;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    @EntityGraph(attributePaths = {"user", "showtime", "showtime.movie", "showtime.hall"})
    Page<Order> findByUser_Id(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"user", "showtime", "showtime.movie", "showtime.hall"})
    Page<Order> findByUser_IdAndStatus(Long userId, OrderStatus status, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"user", "showtime", "showtime.movie", "showtime.hall"})
    Page<Order> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"user", "showtime", "showtime.movie", "showtime.hall"})
    Page<Order> findAll(Specification<Order> specification, Pageable pageable);

    @EntityGraph(attributePaths = {"showtime", "showtime.movie"})
    @Query("select o from Order o where o.status = :status")
    java.util.List<Order> findOrdersWithMovieByStatus(@Param("status") OrderStatus status);

    long countByStatus(OrderStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"user", "showtime", "showtime.movie", "showtime.hall"})
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findDetailById(@Param("id") Long id);

    boolean existsByOrderNo(String orderNo);

    boolean existsByPickupCode(String pickupCode);
}
