package com.rentvideo.repository;

import com.rentvideo.model.Rental;
import com.rentvideo.model.RentalStatus;
import com.rentvideo.model.User;
import com.rentvideo.model.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {

    long countByUserAndStatus(User user, RentalStatus status);

    long countByUserIdAndStatus(Long userId, RentalStatus status);

    List<Rental> findByUserAndStatus(User user, RentalStatus status);

    List<Rental> findByUserOrderByRentalDateDesc(User user);

    Optional<Rental> findByUserAndVideoAndStatus(User user, Video video, RentalStatus status);

    Optional<Rental> findByVideoAndStatus(Video video, RentalStatus status);

    List<Rental> findAllByOrderByRentalDateDesc();
}
