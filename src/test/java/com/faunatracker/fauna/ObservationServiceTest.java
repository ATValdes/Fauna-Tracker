// package com.faunatracker.fauna;

// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.ArgumentMatchers.isNull;
// import static org.mockito.Mockito.*;

// import java.util.List;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.MockitoAnnotations;

// import com.faunatracker.fauna.model.Observation;
// import com.faunatracker.fauna.repository.ObservationRepository;
// import com.faunatracker.fauna.service.ObservationService;

// public class ObservationServiceTest {
//     @Mock
//     private ObservationRepository observationRepository;

//     @InjectMocks
//     private ObservationService observationService;

//     @BeforeEach
//     void setUp() {
//         MockitoAnnotations.openMocks(this);
//     }

//     //Test methods here

//     @Test
//     void testSearchPagination() {
//         Observation observation1 = new Observation();
//         observation1.setSpecies("Lion");
//         observation1.setId(1L);

//         Observation observation2 = new Observation();
//         observation2.setSpecies("Tiger");
//         observation2.setId(2L);

//         List<Observation> mockObservations = List.of(observation1, observation2);

//         // Given
//         String species = "Lion";
//         Long userId = 1L;
//         // When
//         observationService.search(species, null, null, userId, null);
//         // Then
//         verify(observationRepository).findAll(any(), isNull());
//     }
// }
