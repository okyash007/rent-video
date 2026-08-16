package com.rentvideo.controller;

import com.rentvideo.dto.ApiResponse;
import com.rentvideo.dto.RentalResponse;
import com.rentvideo.service.RentalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    /**
     * Rent a video
     * Mapped to both /api/videos/{videoId}/rent and /videos/{videoId}/rent as required
     */
    @PostMapping({"/api/videos/{videoId}/rent", "/videos/{videoId}/rent"})
    public ResponseEntity<ApiResponse<RentalResponse>> rentVideo(
            @PathVariable Long videoId,
            Authentication authentication) {
        RentalResponse rental = rentalService.rentVideo(videoId, authentication.getName());
        return new ResponseEntity<>(
                ApiResponse.success("Video rented successfully", rental),
                HttpStatus.CREATED
        );
    }

    /**
     * Return a rented video
     * Mapped to /api/videos/{videoId}/return, /videos/{videoId}/return, and /books/{videoId}/return
     */
    @PostMapping({"/api/videos/{videoId}/return", "/videos/{videoId}/return", "/books/{videoId}/return"})
    public ResponseEntity<ApiResponse<RentalResponse>> returnVideo(
            @PathVariable Long videoId,
            Authentication authentication) {
        RentalResponse rental = rentalService.returnVideo(videoId, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Video returned successfully", rental));
    }

    /**
     * Get all rentals for the current logged-in user
     */
    @GetMapping("/api/rentals/my-rentals")
    public ResponseEntity<ApiResponse<List<RentalResponse>>> getMyRentals(Authentication authentication) {
        List<RentalResponse> rentals = rentalService.getUserRentals(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("User rentals retrieved successfully", rentals));
    }

    /**
     * Get active rentals for the current logged-in user
     */
    @GetMapping("/api/rentals/active")
    public ResponseEntity<ApiResponse<List<RentalResponse>>> getMyActiveRentals(Authentication authentication) {
        List<RentalResponse> rentals = rentalService.getActiveRentals(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Active rentals retrieved successfully", rentals));
    }

    /**
     * Get all rentals in the system (ADMIN only)
     */
    @GetMapping("/api/rentals/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<RentalResponse>>> getAllRentals() {
        List<RentalResponse> rentals = rentalService.getAllRentals();
        return ResponseEntity.ok(ApiResponse.success("All system rentals retrieved successfully", rentals));
    }
}
