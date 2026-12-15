package com.movieticket.movie;

import com.movieticket.common.PageResponse;
import com.movieticket.common.PageValidator;
import com.movieticket.common.exception.ApiException;
import com.movieticket.movie.dto.MovieDetailResponse;
import com.movieticket.movie.dto.MovieRequest;
import com.movieticket.movie.dto.MovieResponse;
import com.movieticket.movie.dto.MovieStatusRequest;
import com.movieticket.showtime.Showtime;
import com.movieticket.showtime.ShowtimeRepository;
import com.movieticket.showtime.dto.ShowtimeResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Collator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final ShowtimeRepository showtimeRepository;

    public MovieService(MovieRepository movieRepository, ShowtimeRepository showtimeRepository) {
        this.movieRepository = movieRepository;
        this.showtimeRepository = showtimeRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<MovieResponse> list(
            String keyword,
            String genre,
            MovieStatus status,
            int page,
            int pageSize
    ) {
        PageValidator.validate(page, pageSize);
        String normalizedKeyword = normalizeFilter(keyword, 100, "搜索关键字");
        String normalizedGenre = normalizeFilter(genre, 50, "类型筛选条件");

        Specification<Movie> specification = (root, query, cb) -> cb.conjunction();
        if (normalizedKeyword != null) {
            String pattern = likePattern(normalizedKeyword.toLowerCase(Locale.ROOT));
            specification = specification.and((root, query, cb) ->
                    cb.like(cb.lower(root.<String>get("title")), pattern, '\\'));
        }
        if (normalizedGenre != null) {
            String pattern = likePattern(normalizedGenre);
            specification = specification.and((root, query, cb) ->
                    cb.like(root.<String>get("genre"), pattern, '\\'));
        }
        if (status != null) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(root.get("status"), status));
        }

        Pageable pageable = PageRequest.of(
                page - 1,
                pageSize,
                Sort.by(Sort.Order.desc("releaseDate"), Sort.Order.desc("id"))
        );
        Page<Movie> movies = movieRepository.findAll(specification, pageable);
        return PageResponse.of(movies.map(MovieResponse::from));
    }

    @Transactional(readOnly = true)
    public List<String> listGenres() {
        Set<String> genres = new TreeSet<>(Collator.getInstance(Locale.CHINA));
        for (String rawGenre : movieRepository.findDistinctGenres()) {
            if (!StringUtils.hasText(rawGenre)) {
                continue;
            }
            for (String token : rawGenre.split("[/、,，|]")) {
                String genre = token.trim();
                if (!genre.isEmpty()) {
                    genres.add(genre);
                }
            }
        }
        return new ArrayList<>(genres);
    }

    @Transactional(readOnly = true)
    public MovieDetailResponse detail(Long id) {
        Movie movie = findMovie(id);
        List<Showtime> futureShowtimes =
                showtimeRepository.findByMovie_IdAndStartTimeAfterOrderByStartTimeAsc(id, LocalDateTime.now());
        List<ShowtimeResponse> showtimes = futureShowtimes.stream()
                .map(ShowtimeResponse::from)
                .toList();
        return MovieDetailResponse.of(movie, showtimes);
    }

    @Transactional
    public MovieResponse create(MovieRequest request) {
        Movie movie = new Movie(
                request.title().trim(),
                request.director().trim(),
                request.actors().trim(),
                request.genre().trim(),
                request.durationMinutes(),
                normalizeRating(request.rating()),
                request.posterUrl().trim(),
                request.description().trim(),
                request.releaseDate(),
                request.status()
        );
        return MovieResponse.from(movieRepository.saveAndFlush(movie));
    }

    @Transactional
    public MovieResponse update(Long id, MovieRequest request) {
        Movie movie = findMovie(id);
        movie.update(
                request.title().trim(),
                request.director().trim(),
                request.actors().trim(),
                request.genre().trim(),
                request.durationMinutes(),
                normalizeRating(request.rating()),
                request.posterUrl().trim(),
                request.description().trim(),
                request.releaseDate(),
                request.status()
        );
        return MovieResponse.from(movieRepository.saveAndFlush(movie));
    }

    @Transactional
    public MovieResponse updateStatus(Long id, MovieStatusRequest request) {
        Movie movie = findMovie(id);
        movie.changeStatus(request.status());
        return MovieResponse.from(movieRepository.saveAndFlush(movie));
    }

    private Movie findMovie(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "电影不存在"));
    }

    private String normalizeFilter(String value, int maxLength, String label) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new ApiException(HttpStatus.BAD_REQUEST, label + "长度不能超过 " + maxLength + " 个字符");
        }
        return trimmed;
    }

    private String likePattern(String value) {
        String escaped = value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    private BigDecimal normalizeRating(BigDecimal rating) {
        return rating.setScale(1, RoundingMode.HALF_UP);
    }
}
