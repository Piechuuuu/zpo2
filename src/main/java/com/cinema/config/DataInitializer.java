package com.cinema.config;

import com.cinema.entity.*;
import com.cinema.enums.Role;
import com.cinema.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final MovieRepository movieRepository;
    private final HallRepository hallRepository;
    private final ScreeningRepository screeningRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initUsers();
        List<Movie> movies = initMovies();
        List<Hall> halls = initHalls();
        initScreenings(movies, halls);
    }

    private void initUsers() {
        Stream.of(
                AppUser.builder().username("user1").password(passwordEncoder.encode("user1")).role(Role.ROLE_USER).build(),
                AppUser.builder().username("user2").password(passwordEncoder.encode("user2")).role(Role.ROLE_USER).build(),
                AppUser.builder().username("cashier").password(passwordEncoder.encode("cashier")).role(Role.ROLE_CASHIER).build()
        ).forEach(userRepository::save);
    }

    private List<Movie> initMovies() {
        return Stream.of(
                Movie.builder().title("Incepcja").genre("Sci-Fi").durationMinutes(148).description("Film o snach w snach").build(),
                Movie.builder().title("Gladiator").genre("Akcja").durationMinutes(155).description("Rzymski general staje sie gladiatorem").build(),
                Movie.builder().title("Shrek").genre("Animacja").durationMinutes(90).description("Przygody zielonego ogra").build()
        ).map(movieRepository::save).toList();
    }

    private List<Hall> initHalls() {
        return Stream.of(
                Hall.builder().name("Sala 1").totalRows(8).seatsPerRow(10).build(),
                Hall.builder().name("Sala 2").totalRows(6).seatsPerRow(8).build()
        ).map(hallRepository::save).toList();
    }

    private void initScreenings(List<Movie> movies, List<Hall> halls) {
        LocalDateTime now = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);

        Stream.of(
                Screening.builder().movie(movies.get(0)).hall(halls.get(0)).screeningTime(now).price(25.0).build(),
                Screening.builder().movie(movies.get(0)).hall(halls.get(0)).screeningTime(now.plusHours(4)).price(30.0).build(),
                Screening.builder().movie(movies.get(1)).hall(halls.get(1)).screeningTime(now.plusHours(2)).price(28.0).build(),
                Screening.builder().movie(movies.get(2)).hall(halls.get(0)).screeningTime(now.plusDays(1)).price(20.0).build(),
                Screening.builder().movie(movies.get(2)).hall(halls.get(1)).screeningTime(now.plusDays(1).plusHours(3)).price(22.0).build()
        ).forEach(screeningRepository::save);
    }
}
