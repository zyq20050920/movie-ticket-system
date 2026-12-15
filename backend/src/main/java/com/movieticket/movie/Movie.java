package com.movieticket.movie;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "movies")
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 100)
    private String director;

    @Column(nullable = false, length = 500)
    private String actors;

    @Column(nullable = false, length = 100)
    private String genre;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(nullable = false, precision = 3, scale = 1)
    private BigDecimal rating;

    @Column(name = "poster_url", nullable = false, length = 500)
    private String posterUrl;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "release_date", nullable = false)
    private LocalDate releaseDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MovieStatus status;

    protected Movie() {
    }

    public Movie(
            String title,
            String director,
            String actors,
            String genre,
            Integer durationMinutes,
            BigDecimal rating,
            String posterUrl,
            String description,
            LocalDate releaseDate,
            MovieStatus status
    ) {
        update(title, director, actors, genre, durationMinutes, rating, posterUrl, description, releaseDate, status);
    }

    public void update(
            String title,
            String director,
            String actors,
            String genre,
            Integer durationMinutes,
            BigDecimal rating,
            String posterUrl,
            String description,
            LocalDate releaseDate,
            MovieStatus status
    ) {
        this.title = title;
        this.director = director;
        this.actors = actors;
        this.genre = genre;
        this.durationMinutes = durationMinutes;
        this.rating = rating;
        this.posterUrl = posterUrl;
        this.description = description;
        this.releaseDate = releaseDate;
        this.status = status;
    }

    public void changeStatus(MovieStatus status) {
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDirector() {
        return director;
    }

    public String getActors() {
        return actors;
    }

    public String getGenre() {
        return genre;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public MovieStatus getStatus() {
        return status;
    }
}
