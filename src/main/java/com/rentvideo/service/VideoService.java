package com.rentvideo.service;

import com.rentvideo.dto.VideoRequest;
import com.rentvideo.dto.VideoResponse;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.model.Video;
import com.rentvideo.repository.VideoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VideoService {

    private final VideoRepository videoRepository;

    public VideoService(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    @Transactional(readOnly = true)
    public List<VideoResponse> getAllVideos(Boolean available, String genre, String director, String search) {
        List<Video> videos;

        if (available != null && available) {
            videos = videoRepository.findByAvailableTrue();
        } else if (available != null && !available) {
            videos = videoRepository.findByAvailable(false);
        } else if (genre != null && !genre.trim().isEmpty()) {
            videos = videoRepository.findByGenreIgnoreCase(genre.trim());
        } else if (director != null && !director.trim().isEmpty()) {
            videos = videoRepository.findByDirectorIgnoreCase(director.trim());
        } else if (search != null && !search.trim().isEmpty()) {
            videos = videoRepository.findByTitleContainingIgnoreCase(search.trim());
        } else {
            videos = videoRepository.findAll();
        }

        return videos.stream()
                .map(VideoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VideoResponse> getAvailableVideos() {
        return videoRepository.findByAvailableTrue().stream()
                .map(VideoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public VideoResponse getVideoById(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        return VideoResponse.fromEntity(video);
    }

    @Transactional
    public VideoResponse createVideo(VideoRequest request) {
        Boolean isAvailable = (request.getAvailable() != null) ? request.getAvailable() : true;

        Video video = new Video(
                request.getTitle().trim(),
                request.getDirector().trim(),
                request.getGenre().trim(),
                isAvailable
        );

        Video savedVideo = videoRepository.save(video);
        return VideoResponse.fromEntity(savedVideo);
    }

    @Transactional
    public VideoResponse updateVideo(Long id, VideoRequest request) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));

        video.setTitle(request.getTitle().trim());
        video.setDirector(request.getDirector().trim());
        video.setGenre(request.getGenre().trim());
        if (request.getAvailable() != null) {
            video.setAvailable(request.getAvailable());
        }

        Video updatedVideo = videoRepository.save(video);
        return VideoResponse.fromEntity(updatedVideo);
    }

    @Transactional
    public void deleteVideo(Long id) {
        if (!videoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Video not found with id: " + id);
        }
        videoRepository.deleteById(id);
    }
}
