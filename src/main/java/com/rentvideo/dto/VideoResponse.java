package com.rentvideo.dto;

import com.rentvideo.model.Video;

import java.time.LocalDateTime;

public class VideoResponse {

    private Long id;
    private String title;
    private String director;
    private String genre;
    private Boolean available;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public VideoResponse() {
    }

    public VideoResponse(Long id, String title, String director, String genre, Boolean available, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.director = director;
        this.genre = genre;
        this.available = available;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static VideoResponse fromEntity(Video video) {
        if (video == null) {
            return null;
        }
        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getDirector(),
                video.getGenre(),
                video.getAvailable(),
                video.getCreatedAt(),
                video.getUpdatedAt()
        );
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
