package com.rentvideo.service;

import com.rentvideo.dto.RentalResponse;
import com.rentvideo.exception.BadRequestException;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.model.Rental;
import com.rentvideo.model.RentalStatus;
import com.rentvideo.model.User;
import com.rentvideo.model.Video;
import com.rentvideo.repository.RentalRepository;
import com.rentvideo.repository.UserRepository;
import com.rentvideo.repository.VideoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RentalService {

    public static final int MAX_ACTIVE_RENTALS = 2;

    private final RentalRepository rentalRepository;
    private final VideoRepository videoRepository;
    private final UserRepository userRepository;

    public RentalService(RentalRepository rentalRepository,
                         VideoRepository videoRepository,
                         UserRepository userRepository) {
        this.rentalRepository = rentalRepository;
        this.videoRepository = videoRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public RentalResponse rentVideo(Long videoId, String userEmail) {
        User user = userRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        // Enforce maximum 2 active rentals constraint
        long activeRentalsCount = rentalRepository.countByUserAndStatus(user, RentalStatus.ACTIVE);
        if (activeRentalsCount >= MAX_ACTIVE_RENTALS) {
            throw new BadRequestException("Maximum rental limit reached. A user can have at most " +
                    MAX_ACTIVE_RENTALS + " active rentals at a time.");
        }

        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + videoId));

        if (!Boolean.TRUE.equals(video.getAvailable())) {
            throw new BadRequestException("Video '" + video.getTitle() + "' is currently unavailable for rent.");
        }

        // Check if user already rented this exact video
        if (rentalRepository.findByUserAndVideoAndStatus(user, video, RentalStatus.ACTIVE).isPresent()) {
            throw new BadRequestException("You currently have an active rental for this video.");
        }

        // Mark video unavailable
        video.setAvailable(false);
        videoRepository.save(video);

        // Create and save rental
        Rental rental = new Rental(user, video);
        Rental savedRental = rentalRepository.save(rental);

        return RentalResponse.fromEntity(savedRental);
    }

    @Transactional
    public RentalResponse returnVideo(Long videoId, String userEmail) {
        User user = userRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + videoId));

        Rental activeRental = rentalRepository.findByUserAndVideoAndStatus(user, video, RentalStatus.ACTIVE)
                .orElseThrow(() -> new BadRequestException("No active rental found for video '" + video.getTitle() +
                        "' (id: " + videoId + ") under user account: " + userEmail));

        // Mark rental returned
        activeRental.setStatus(RentalStatus.RETURNED);
        activeRental.setReturnDate(LocalDateTime.now());
        Rental savedRental = rentalRepository.save(activeRental);

        // Mark video available again
        video.setAvailable(true);
        videoRepository.save(video);

        return RentalResponse.fromEntity(savedRental);
    }

    @Transactional(readOnly = true)
    public List<RentalResponse> getUserRentals(String userEmail) {
        User user = userRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        return rentalRepository.findByUserOrderByRentalDateDesc(user).stream()
                .map(RentalResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RentalResponse> getActiveRentals(String userEmail) {
        User user = userRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        return rentalRepository.findByUserAndStatus(user, RentalStatus.ACTIVE).stream()
                .map(RentalResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RentalResponse> getAllRentals() {
        return rentalRepository.findAllByOrderByRentalDateDesc().stream()
                .map(RentalResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
