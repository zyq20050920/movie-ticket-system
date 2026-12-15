package com.movieticket.showtime;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    @Override
    @EntityGraph(attributePaths = {"movie", "hall"})
    Page<Showtime> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"hall"})
    List<Showtime> findByMovie_IdAndStartTimeAfterOrderByStartTimeAsc(Long movieId, LocalDateTime now);

    @Query("""
            select count(s)
            from Showtime s
            where s.hall.id = :hallId
              and s.startTime < :endTime
              and s.endTime > :startTime
              and s.id <> :excludeId
            """)
    long countConflicts(
            @Param("hallId") Long hallId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("excludeId") Long excludeId
    );
}
