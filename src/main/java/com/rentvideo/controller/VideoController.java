package com.rentvideo.controller;

import com.rentvideo.dto.ApiResponse;
import com.rentvideo.dto.VideoRequest;
import com.rentvideo.dto.VideoResponse;
import com.rentvideo.service.VideoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    /**
     * Browse videos (Accessible by CUSTOMER and ADMIN)
     * Optional query parameters: available, genre, director, search
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<VideoResponse>>> getAllVideos(
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String director,
            @RequestParam(required = false) String search) {
        List<VideoResponse> videos = videoService.getAllVideos(available, genre, director, search);
        return ResponseEntity.ok(ApiResponse.success("Videos retrieved successfully", videos));
    }

    /**
     * Browse only available videos (Accessible by CUSTOMER and ADMIN)
     */
    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<VideoResponse>>> getAvailableVideos() {
        List<VideoResponse> videos = videoService.getAvailableVideos();
        return ResponseEntity.ok(ApiResponse.success("Available videos retrieved successfully", videos));
    }

    /**
     * Get video by ID (Accessible by CUSTOMER and ADMIN)
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<VideoResponse>> getVideoById(@PathVariable Long id) {
        VideoResponse video = videoService.getVideoById(id);
        return ResponseEntity.ok(ApiResponse.success("Video retrieved successfully", video));
    }

    /**
     * Create a new video (ADMIN only)
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<VideoResponse>> createVideo(@Valid @RequestBody VideoRequest request) {
        VideoResponse video = videoService.createVideo(request);
        return new ResponseEntity<>(
                ApiResponse.success("Video created successfully", video),
                HttpStatus.CREATED
        );
    }

    /**
     * Update an existing video (ADMIN only)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<VideoResponse>> updateVideo(
            @PathVariable Long id,
            @Valid @RequestBody VideoRequest request) {
        VideoResponse updatedVideo = videoService.updateVideo(id, request);
        return ResponseEntity.ok(ApiResponse.success("Video updated successfully", updatedVideo));
    }

    /**
     * Delete a video (ADMIN only)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteVideo(@PathVariable Long id) {
        videoService.deleteVideo(id);
        return ResponseEntity.ok(ApiResponse.success("Video deleted successfully with id: " + id, null));
    }
}
