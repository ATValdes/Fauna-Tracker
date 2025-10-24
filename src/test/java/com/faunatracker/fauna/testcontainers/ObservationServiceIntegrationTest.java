package com.faunatracker.fauna.testcontainers;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.faunatracker.fauna.dto.ObservationResponseDTO;
import com.faunatracker.fauna.model.Observation;
import com.faunatracker.fauna.model.User;
import com.faunatracker.fauna.repository.ObservationRepository;
import com.faunatracker.fauna.repository.UserRepository;
import com.faunatracker.fauna.service.ObservationService;

@SpringBootTest
@Testcontainers
@ExtendWith(SpringExtension.class)
class ObservationRepositoryIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("fauna_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private ObservationRepository observationRepository;

    @Autowired
    private ObservationService observationService;

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    private User testUser2;

    @BeforeEach
    void setUp() {
        // crear usuarios base para las observaciones
        testUser = new User();
        testUser.setUsername("juan");
        testUser.setEmail("juan@test.com");
        testUser.setPassword("1234");
        userRepository.save(testUser);

        testUser2 = new User();
        testUser2.setUsername("maria");
        testUser2.setEmail("maria@test.com");
        testUser2.setPassword("1234");
        userRepository.save(testUser2); 

        // crear algunas observaciones
        Observation obs1 = new Observation();
        obs1.setSpecies("Zorro");
        obs1.setObservedAt(LocalDate.of(2024, 10, 1));
        obs1.setLatitude(-38.0);
        obs1.setLongitude(-57.5);
        obs1.setIsPublic(true);
        obs1.setUser(testUser);

        Observation obs2 = new Observation();
        obs2.setSpecies("Gato");
        obs2.setObservedAt(LocalDate.of(2024, 10, 5));
        obs2.setLatitude(-38.2);
        obs2.setLongitude(-57.6);
        obs2.setIsPublic(false);
        obs2.setUser(testUser);

        observationRepository.saveAll(List.of(obs1, obs2));
    }

    @AfterEach
    void tearDown() {
        observationRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void shouldFindAllObservations() {
        Page<ObservationResponseDTO> result = observationService.search(null, null, null, null, false, testUser.getId());
        assertThat(result).hasSize(2);
    }

    @Test
    void shouldFindPublicObservations() {
        Page<ObservationResponseDTO> result = observationService.search(null, null, null, null, false, testUser2.getId());
        assertThat(result).hasSize(1);
        assertThat(result.getContent().get(0).getSpecies()).isEqualTo("Zorro");
    }

    @Test
    void shouldFilterBySpeciesAndDateRange() {
        LocalDate from = LocalDate.of(2024, 9, 30);
        LocalDate to = LocalDate.of(2024, 10, 3);

        Page<ObservationResponseDTO> result = observationService.search("Zor", from, to, null, false, testUser.getId());
        

        assertThat(result).hasSize(1);
        assertThat(result.getContent().get(0).getSpecies()).isEqualTo("Zorro");
    }

    @Test
    void shouldFindNothing() {
        Page<ObservationResponseDTO> result = observationService.search("Gato", null, null, null, false, testUser2.getId());

        assertThat(result).hasSize(0);
    }
}
