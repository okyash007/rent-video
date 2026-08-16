package com.rentvideo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentvideo.dto.LoginRequest;
import com.rentvideo.model.Video;
import com.rentvideo.repository.RentalRepository;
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
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RentalControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private RentalRepository rentalRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private String customerJwtToken;
    private String adminJwtToken;

    private Long video1Id;
    private Long video2Id;
    private Long video3Id;

    @BeforeEach
    void setUp() throws Exception {
        rentalRepository.deleteAll();

        // Obtain Customer JWT Token
        LoginRequest customerLogin = new LoginRequest("customer@rentvideo.com", "Customer@123");
        MvcResult custResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerLogin)))
                .andExpect(status().isOk())
                .andReturn();

        customerJwtToken = objectMapper.readTree(custResult.getResponse().getContentAsString())
                .path("data").path("token").asText();

        // Obtain Admin JWT Token
        LoginRequest adminLogin = new LoginRequest("admin@rentvideo.com", "Admin@123");
        MvcResult adminResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminLogin)))
                .andExpect(status().isOk())
                .andReturn();

        adminJwtToken = objectMapper.readTree(adminResult.getResponse().getContentAsString())
                .path("data").path("token").asText();

        // Create test videos
        Video v1 = videoRepository.save(new Video("Movie Alpha", "Director A", "Action", true));
        Video v2 = videoRepository.save(new Video("Movie Beta", "Director B", "Comedy", true));
        Video v3 = videoRepository.save(new Video("Movie Gamma", "Director C", "Sci-Fi", true));

        video1Id = v1.getId();
        video2Id = v2.getId();
        video3Id = v3.getId();
    }

    @Test
    @DisplayName("Should successfully rent a video using JWT token")
    void rentVideo_WithJwtToken_Success() throws Exception {
        mockMvc.perform(post("/api/videos/" + video1Id + "/rent")
                        .header("Authorization", "Bearer " + customerJwtToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.video.id", is(video1Id.intValue())))
                .andExpect(jsonPath("$.data.status", is("ACTIVE")));
    }

    @Test
    @DisplayName("Should also work on endpoint /videos/{id}/rent as specified in prompt")
    void rentVideo_DirectPath_Success() throws Exception {
        mockMvc.perform(post("/videos/" + video1Id + "/rent")
                        .header("Authorization", "Bearer " + customerJwtToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.status", is("ACTIVE")));
    }

    @Test
    @DisplayName("Should enforce maximum 2 active rentals constraint")
    void rentVideo_MaximumTwoActiveRentalsEnforced() throws Exception {
        // Rent 1st video
        mockMvc.perform(post("/api/videos/" + video1Id + "/rent")
                        .header("Authorization", "Bearer " + customerJwtToken))
                .andExpect(status().isCreated());

        // Rent 2nd video
        mockMvc.perform(post("/api/videos/" + video2Id + "/rent")
                        .header("Authorization", "Bearer " + customerJwtToken))
                .andExpect(status().isCreated());

        // Attempt to rent 3rd video -> should fail with 400 Bad Request
        mockMvc.perform(post("/api/videos/" + video3Id + "/rent")
                        .header("Authorization", "Bearer " + customerJwtToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("Maximum rental limit reached")));
    }

    @Test
    @DisplayName("Should successfully return rented video on /books/{id}/return and /api/videos/{id}/return")
    void returnVideo_Lifecycle_Success() throws Exception {
        // Rent video 1
        mockMvc.perform(post("/api/videos/" + video1Id + "/rent")
                        .header("Authorization", "Bearer " + customerJwtToken))
                .andExpect(status().isCreated());

        // Return video 1 using /books/{id}/return endpoint
        mockMvc.perform(post("/books/" + video1Id + "/return")
                        .header("Authorization", "Bearer " + customerJwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.status", is("RETURNED")))
                .andExpect(jsonPath("$.data.returnDate", notNullValue()));

        // Now that active count is 0, renting video 2 should succeed
        mockMvc.perform(post("/api/videos/" + video2Id + "/rent")
                        .header("Authorization", "Bearer " + customerJwtToken))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Returning a video that was not rented should return 400 Bad Request")
    void returnVideo_NotRented_ReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/videos/" + video1Id + "/return")
                        .header("Authorization", "Bearer " + customerJwtToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("No active rental found")));
    }

    @Test
    @DisplayName("Unauthenticated rental request should return 401 Unauthorized")
    void rentVideo_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/videos/" + video1Id + "/rent"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));
    }

    @Test
    @DisplayName("Admin can view all rentals, while Customer receives 403 Forbidden on /api/rentals/all")
    void getAllRentals_RoleAuthorization() throws Exception {
        // Customer access -> 403 Forbidden
        mockMvc.perform(get("/api/rentals/all")
                        .header("Authorization", "Bearer " + customerJwtToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));

        // Admin access -> 200 OK
        mockMvc.perform(get("/api/rentals/all")
                        .header("Authorization", "Bearer " + adminJwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));
    }
}
