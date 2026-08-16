package com.rentvideo.service;

import com.rentvideo.dto.RentalResponse;
import com.rentvideo.exception.BadRequestException;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.model.Rental;
import com.rentvideo.model.RentalStatus;
import com.rentvideo.model.Role;
import com.rentvideo.model.User;
import com.rentvideo.model.Video;
import com.rentvideo.repository.RentalRepository;
import com.rentvideo.repository.UserRepository;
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
class RentalServiceTest {

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private VideoRepository videoRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RentalService rentalService;

    private User customer;
    private Video video1;
    private Video video2;

    @BeforeEach
    void setUp() {
        customer = new User("customer@rentvideo.com", "pass", "John", "Doe", Role.CUSTOMER);
        customer.setId(1L);

        video1 = new Video("Inception", "Christopher Nolan", "Sci-Fi", true);
        video1.setId(10L);

        video2 = new Video("The Matrix", "Wachowskis", "Sci-Fi", true);
        video2.setId(20L);
    }

    @Test
    @DisplayName("Should successfully rent a video when user has fewer than 2 active rentals and video is available")
    void rentVideo_Success() {
        when(userRepository.findByEmailIgnoreCase("customer@rentvideo.com")).thenReturn(Optional.of(customer));
        when(rentalRepository.countByUserAndStatus(customer, RentalStatus.ACTIVE)).thenReturn(0L);
        when(videoRepository.findById(10L)).thenReturn(Optional.of(video1));
        when(rentalRepository.findByUserAndVideoAndStatus(customer, video1, RentalStatus.ACTIVE)).thenReturn(Optional.empty());
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> {
            Rental r = inv.getArgument(0);
            r.setId(100L);
            return r;
        });

        RentalResponse response = rentalService.rentVideo(10L, "customer@rentvideo.com");

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals(RentalStatus.ACTIVE, response.getStatus());
        assertFalse(video1.getAvailable());

        verify(videoRepository, times(1)).save(video1);
        verify(rentalRepository, times(1)).save(any(Rental.class));
    }

    @Test
    @DisplayName("Should throw BadRequestException when user already has 2 active rentals")
    void rentVideo_MaxLimitReached_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("customer@rentvideo.com")).thenReturn(Optional.of(customer));
        when(rentalRepository.countByUserAndStatus(customer, RentalStatus.ACTIVE)).thenReturn(2L);

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> rentalService.rentVideo(10L, "customer@rentvideo.com"));

        assertTrue(ex.getMessage().contains("Maximum rental limit reached"));
        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    @DisplayName("Should throw BadRequestException when video is already rented / unavailable")
    void rentVideo_VideoUnavailable_ThrowsException() {
        video1.setAvailable(false);
        when(userRepository.findByEmailIgnoreCase("customer@rentvideo.com")).thenReturn(Optional.of(customer));
        when(rentalRepository.countByUserAndStatus(customer, RentalStatus.ACTIVE)).thenReturn(1L);
        when(videoRepository.findById(10L)).thenReturn(Optional.of(video1));

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> rentalService.rentVideo(10L, "customer@rentvideo.com"));

        assertTrue(ex.getMessage().contains("currently unavailable"));
        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when video ID does not exist")
    void rentVideo_VideoNotFound_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("customer@rentvideo.com")).thenReturn(Optional.of(customer));
        when(rentalRepository.countByUserAndStatus(customer, RentalStatus.ACTIVE)).thenReturn(0L);
        when(videoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> rentalService.rentVideo(999L, "customer@rentvideo.com"));
    }

    @Test
    @DisplayName("Should successfully return a rented video and set availability to true")
    void returnVideo_Success() {
        video1.setAvailable(false);
        Rental activeRental = new Rental(customer, video1);
        activeRental.setId(100L);

        when(userRepository.findByEmailIgnoreCase("customer@rentvideo.com")).thenReturn(Optional.of(customer));
        when(videoRepository.findById(10L)).thenReturn(Optional.of(video1));
        when(rentalRepository.findByUserAndVideoAndStatus(customer, video1, RentalStatus.ACTIVE))
                .thenReturn(Optional.of(activeRental));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        RentalResponse response = rentalService.returnVideo(10L, "customer@rentvideo.com");

        assertNotNull(response);
        assertEquals(RentalStatus.RETURNED, response.getStatus());
        assertNotNull(response.getReturnDate());
        assertTrue(video1.getAvailable());

        verify(videoRepository, times(1)).save(video1);
        verify(rentalRepository, times(1)).save(activeRental);
    }

    @Test
    @DisplayName("Should throw BadRequestException when returning a video without an active rental")
    void returnVideo_NoActiveRental_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("customer@rentvideo.com")).thenReturn(Optional.of(customer));
        when(videoRepository.findById(10L)).thenReturn(Optional.of(video1));
        when(rentalRepository.findByUserAndVideoAndStatus(customer, video1, RentalStatus.ACTIVE))
                .thenReturn(Optional.empty());

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> rentalService.returnVideo(10L, "customer@rentvideo.com"));

        assertTrue(ex.getMessage().contains("No active rental found"));
    }

    @Test
    @DisplayName("Should retrieve active rentals for user")
    void getActiveRentals_Success() {
        Rental activeRental = new Rental(customer, video1);
        activeRental.setId(101L);

        when(userRepository.findByEmailIgnoreCase("customer@rentvideo.com")).thenReturn(Optional.of(customer));
        when(rentalRepository.findByUserAndStatus(customer, RentalStatus.ACTIVE)).thenReturn(List.of(activeRental));

        List<RentalResponse> responses = rentalService.getActiveRentals("customer@rentvideo.com");

        assertEquals(1, responses.size());
        assertEquals(101L, responses.get(0).getId());
    }
}
