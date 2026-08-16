package com.rentvideo.config;

import com.rentvideo.model.Role;
import com.rentvideo.model.User;
import com.rentvideo.model.Video;
import com.rentvideo.repository.UserRepository;
import com.rentvideo.repository.VideoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final VideoRepository videoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           VideoRepository videoRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.videoRepository = videoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedVideos();
    }

    private void seedUsers() {
        if (!userRepository.existsByEmailIgnoreCase("admin@rentvideo.com")) {
            User admin = new User(
                    "admin@rentvideo.com",
                    passwordEncoder.encode("Admin@123"),
                    "Admin",
                    "User",
                    Role.ADMIN
            );
            userRepository.save(admin);
            logger.info("Initialized default ADMIN user: admin@rentvideo.com / Admin@123");
        }

        if (!userRepository.existsByEmailIgnoreCase("customer@rentvideo.com")) {
            User customer = new User(
                    "customer@rentvideo.com",
                    passwordEncoder.encode("Customer@123"),
                    "John",
                    "Doe",
                    Role.CUSTOMER
            );
            userRepository.save(customer);
            logger.info("Initialized default CUSTOMER user: customer@rentvideo.com / Customer@123");
        }
    }

    private void seedVideos() {
        if (videoRepository.count() == 0) {
            List<Video> initialVideos = List.of(
                    new Video("Inception", "Christopher Nolan", "Sci-Fi", true),
                    new Video("The Dark Knight", "Christopher Nolan", "Action", true),
                    new Video("Interstellar", "Christopher Nolan", "Sci-Fi", true),
                    new Video("Pulp Fiction", "Quentin Tarantino", "Crime", true),
                    new Video("The Matrix", "Lana Wachowski, Lilly Wachowski", "Sci-Fi", true),
                    new Video("Spirited Away", "Hayao Miyazaki", "Animation", true)
            );
            videoRepository.saveAll(initialVideos);
            logger.info("Initialized {} sample videos in the catalog", initialVideos.size());
        }
    }
}
