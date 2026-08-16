package com.rentvideo.service;

import com.rentvideo.dto.VideoRequest;
import com.rentvideo.dto.VideoResponse;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.model.Video;
import com.rentvideo.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VideoServiceTest {

    @Mock
    private VideoRepository videoRepository;

    @InjectMocks
    private VideoService videoService;

    private Video video1;
    private Video video2;

    @BeforeEach
    void setUp() {
        video1 = new Video("Inception", "Christopher Nolan", "Sci-Fi", true);
        video1.setId(1L);

        video2 = new Video("The Godfather", "Francis Ford Coppola", "Crime", true);
        video2.setId(2L);
    }

    @Test
    @DisplayName("Should return all videos when no filter applied")
    void getAllVideos_NoFilter_ReturnsAll() {
        when(videoRepository.findAll()).thenReturn(List.of(video1, video2));

        List<VideoResponse> result = videoService.getAllVideos(null, null, null, null);

        assertEquals(2, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        assertEquals("The Godfather", result.get(1).getTitle());
    }

    @Test
    @DisplayName("Should filter available videos")
    void getAllVideos_AvailableFilter_ReturnsAvailable() {
        when(videoRepository.findByAvailableTrue()).thenReturn(List.of(video1));

        List<VideoResponse> result = videoService.getAllVideos(true, null, null, null);

        assertEquals(1, result.size());
        assertTrue(result.get(0).getAvailable());
    }

    @Test
    @DisplayName("Should return video by ID when exists")
    void getVideoById_Exists_ReturnsVideo() {
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video1));

        VideoResponse result = videoService.getVideoById(1L);

        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
        assertEquals("Christopher Nolan", result.getDirector());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when video ID not found")
    void getVideoById_NotFound_ThrowsException() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> videoService.getVideoById(99L));
    }

    @Test
    @DisplayName("Should create new video with available defaulting to true")
    void createVideo_DefaultAvailableTrue_Success() {
        VideoRequest request = new VideoRequest("Interstellar", "Christopher Nolan", "Sci-Fi", null);

        when(videoRepository.save(any(Video.class))).thenAnswer(invocation -> {
            Video v = invocation.getArgument(0);
            v.setId(3L);
            return v;
        });

        VideoResponse result = videoService.createVideo(request);

        assertNotNull(result);
        assertEquals(3L, result.getId());
        assertEquals("Interstellar", result.getTitle());
        assertTrue(result.getAvailable());
        verify(videoRepository, times(1)).save(any(Video.class));
    }

    @Test
    @DisplayName("Should update existing video")
    void updateVideo_Exists_Success() {
        VideoRequest updateRequest = new VideoRequest("Inception 4K Remaster", "Christopher Nolan", "Sci-Fi", false);
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video1));
        when(videoRepository.save(any(Video.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VideoResponse result = videoService.updateVideo(1L, updateRequest);

        assertNotNull(result);
        assertEquals("Inception 4K Remaster", result.getTitle());
        assertFalse(result.getAvailable());
        verify(videoRepository, times(1)).save(video1);
    }

    @Test
    @DisplayName("Should delete video when exists")
    void deleteVideo_Exists_Success() {
        when(videoRepository.existsById(1L)).thenReturn(true);
        doNothing().when(videoRepository).deleteById(1L);

        assertDoesNotThrow(() -> videoService.deleteVideo(1L));
        verify(videoRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent video")
    void deleteVideo_NotFound_ThrowsException() {
        when(videoRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> videoService.deleteVideo(99L));
        verify(videoRepository, never()).deleteById(anyLong());
    }
}
