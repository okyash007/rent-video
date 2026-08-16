package com.rentvideo.dto;

import com.rentvideo.model.Rental;
import com.rentvideo.model.RentalStatus;

import java.time.LocalDateTime;

public class RentalResponse {

    private Long id;
    private UserResponse user;
    private VideoResponse video;
    private LocalDateTime rentalDate;
    private LocalDateTime returnDate;
    private RentalStatus status;

    public RentalResponse() {
    }

    public RentalResponse(Long id, UserResponse user, VideoResponse video, LocalDateTime rentalDate, LocalDateTime returnDate, RentalStatus status) {
        this.id = id;
        this.user = user;
        this.video = video;
        this.rentalDate = rentalDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public static RentalResponse fromEntity(Rental rental) {
        if (rental == null) {
            return null;
        }
        return new RentalResponse(
                rental.getId(),
                UserResponse.fromEntity(rental.getUser()),
                VideoResponse.fromEntity(rental.getVideo()),
                rental.getRentalDate(),
                rental.getReturnDate(),
                rental.getStatus()
        );
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UserResponse getUser() {
        return user;
    }

    public void setUser(UserResponse user) {
        this.user = user;
    }

    public VideoResponse getVideo() {
        return video;
    }

    public void setVideo(VideoResponse video) {
        this.video = video;
    }

    public LocalDateTime getRentalDate() {
        return rentalDate;
    }

    public void setRentalDate(LocalDateTime rentalDate) {
        this.rentalDate = rentalDate;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }

    public RentalStatus getStatus() {
        return status;
    }

    public void setStatus(RentalStatus status) {
        this.status = status;
    }
}
