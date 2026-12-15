package com.movieticket.showtime;

import com.movieticket.common.PageResponse;
import com.movieticket.common.PageValidator;
import com.movieticket.common.exception.ApiException;
import com.movieticket.hall.Hall;
import com.movieticket.hall.HallRepository;
import com.movieticket.movie.Movie;
import com.movieticket.movie.MovieRepository;
import com.movieticket.showtime.dto.AdminShowtimeResponse;
import com.movieticket.showtime.dto.ShowtimeRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShowtimeService {

    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final HallRepository hallRepository;

    public ShowtimeService(
            ShowtimeRepository showtimeRepository,
            MovieRepository movieRepository,
            HallRepository hallRepository
    ) {
        this.showtimeRepository = showtimeRepository;
        this.movieRepository = movieRepository;
        this.hallRepository = hallRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminShowtimeResponse> list(int page, int pageSize) {
        PageValidator.validate(page, pageSize);
        Page<Showtime> showtimes = showtimeRepository.findAll(
                PageRequest.of(
                        page - 1,
                        pageSize,
                        Sort.by(Sort.Order.asc("startTime"), Sort.Order.asc("id"))
                )
        );
        return PageResponse.of(showtimes.map(AdminShowtimeResponse::from));
    }

    @Transactional
    public AdminShowtimeResponse create(ShowtimeRequest request) {
        Movie movie = findMovie(request.movieId());
        Hall hall = findHall(request.hallId());
        validateTimeRange(request.startTime(), request.endTime());
        ensureNoConflict(hall.getId(), request.startTime(), request.endTime(), -1L);

        Showtime showtime = new Showtime(
                movie,
                hall,
                request.startTime(),
                request.endTime(),
                normalizePrice(request.price()),
                ShowtimeStatus.ON_SALE
        );
        return AdminShowtimeResponse.from(showtimeRepository.saveAndFlush(showtime));
    }

    @Transactional
    public AdminShowtimeResponse update(Long id, ShowtimeRequest request) {
        Showtime showtime = findShowtime(id);
        Movie movie = findMovie(request.movieId());
        Hall hall = findHall(request.hallId());
        validateTimeRange(request.startTime(), request.endTime());
        ensureNoConflict(hall.getId(), request.startTime(), request.endTime(), id);

        showtime.update(
                movie,
                hall,
                request.startTime(),
                request.endTime(),
                normalizePrice(request.price())
        );
        return AdminShowtimeResponse.from(showtimeRepository.saveAndFlush(showtime));
    }

    @Transactional
    public void delete(Long id) {
        Showtime showtime = findShowtime(id);
        try {
            showtimeRepository.delete(showtime);
            showtimeRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(HttpStatus.CONFLICT, "该场次已被订单引用，无法删除");
        }
    }

    private Showtime findShowtime(Long id) {
        return showtimeRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "场次不存在"));
    }

    private Movie findMovie(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "电影不存在"));
    }

    private Hall findHall(Long id) {
        return hallRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "影厅不存在"));
    }

    private void validateTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        if (!endTime.isAfter(startTime)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "结束时间必须晚于开始时间");
        }
        if (!startTime.isAfter(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "开始时间必须晚于当前时间");
        }
    }

    private void ensureNoConflict(Long hallId, LocalDateTime startTime, LocalDateTime endTime, Long excludeId) {
        if (showtimeRepository.countConflicts(hallId, startTime, endTime, excludeId) > 0) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "该影厅在该时间段已有场次，请调整时间或影厅"
            );
        }
    }

    private BigDecimal normalizePrice(BigDecimal price) {
        return price.setScale(2, RoundingMode.HALF_UP);
    }
}
