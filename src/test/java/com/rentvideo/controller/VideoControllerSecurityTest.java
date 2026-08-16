package com.rentvideo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentvideo.dto.VideoRequest;
import com.rentvideo.model.Video;
import com.rentvideo.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VideoControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Long sampleVideoId;

    @BeforeEach
    void setUp() {
        Video video = videoRepository.save(new Video("Dune: Part Two", "Denis Villeneuve", "Sci-Fi", true));
        sampleVideoId = video.getId();
    }

    @Test
    @DisplayName("GET /api/videos without authentication should return 401 Unauthorized")
    void getVideos_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/videos"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)))
                .andExpect(jsonPath("$.error", is("Unauthorized")));
    }

    @Test
    @DisplayName("GET /api/videos with CUSTOMER role should succeed (200 OK)")
    void getVideos_CustomerRole_Success() throws Exception {
        mockMvc.perform(get("/api/videos")
                        .with(httpBasic("customer@rentvideo.com", "Customer@123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data", isA(Iterable.class)));
    }

    @Test
    @DisplayName("GET /api/videos with ADMIN role should succeed (200 OK)")
    void getVideos_AdminRole_Success() throws Exception {
        mockMvc.perform(get("/api/videos")
                        .with(httpBasic("admin@rentvideo.com", "Admin@123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));
    }

    @Test
    @DisplayName("POST /api/videos with CUSTOMER role should return 403 Forbidden")
    void createVideo_CustomerRole_Forbidden() throws Exception {
        VideoRequest request = new VideoRequest("Avatar", "James Cameron", "Sci-Fi", true);

        mockMvc.perform(post("/api/videos")
                        .with(httpBasic("customer@rentvideo.com", "Customer@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")));
    }

    @Test
    @DisplayName("POST /api/videos with ADMIN role should succeed (201 Created)")
    void createVideo_AdminRole_Success() throws Exception {
        VideoRequest request = new VideoRequest("Oppenheimer", "Christopher Nolan", "Drama", true);

        mockMvc.perform(post("/api/videos")
                        .with(httpBasic("admin@rentvideo.com", "Admin@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.title", is("Oppenheimer")))
                .andExpect(jsonPath("$.data.available", is(true)));
    }

    @Test
    @DisplayName("PUT /api/videos/{id} with CUSTOMER role should return 403 Forbidden")
    void updateVideo_CustomerRole_Forbidden() throws Exception {
        VideoRequest request = new VideoRequest("Dune: Part Two (IMAX)", "Denis Villeneuve", "Sci-Fi", false);

        mockMvc.perform(put("/api/videos/" + sampleVideoId)
                        .with(httpBasic("customer@rentvideo.com", "Customer@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));
    }

    @Test
    @DisplayName("PUT /api/videos/{id} with ADMIN role should succeed (200 OK)")
    void updateVideo_AdminRole_Success() throws Exception {
        VideoRequest request = new VideoRequest("Dune: Part Two (4K)", "Denis Villeneuve", "Sci-Fi", true);

        mockMvc.perform(put("/api/videos/" + sampleVideoId)
                        .with(httpBasic("admin@rentvideo.com", "Admin@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.title", is("Dune: Part Two (4K)")));
    }

    @Test
    @DisplayName("DELETE /api/videos/{id} with CUSTOMER role should return 403 Forbidden")
    void deleteVideo_CustomerRole_Forbidden() throws Exception {
        mockMvc.perform(delete("/api/videos/" + sampleVideoId)
                        .with(httpBasic("customer@rentvideo.com", "Customer@123")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));
    }

    @Test
    @DisplayName("DELETE /api/videos/{id} with ADMIN role should succeed (200 OK)")
    void deleteVideo_AdminRole_Success() throws Exception {
        Video toDelete = videoRepository.save(new Video("Temp Video", "Director", "Action", true));

        mockMvc.perform(delete("/api/videos/" + toDelete.getId())
                        .with(httpBasic("admin@rentvideo.com", "Admin@123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", containsString("deleted successfully")));
    }

    @Test
    @DisplayName("GET /api/videos/{id} with non-existent ID should return 404 Not Found")
    void getVideo_NotFound_Returns404() throws Exception {
        mockMvc.perform(get("/api/videos/999999")
                        .with(httpBasic("customer@rentvideo.com", "Customer@123")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }
}
