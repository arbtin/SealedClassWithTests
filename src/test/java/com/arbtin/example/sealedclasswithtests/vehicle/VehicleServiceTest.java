package com.arbtin.example.sealedclasswithtests.vehicle;

import com.arbtin.example.sealedclasswithtests.response.Result;
import com.arbtin.example.sealedclasswithtests.response.ResultResponses;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.arbtin.example.sealedclasswithtests.vehicle.VehicleBuilder.vehicle;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository; // <-- We Mock the repository

    @InjectMocks
    VehicleService mockVehicleService; // <-- this is the class we are testing

    Instant testDate = Instant.parse("2021-01-01T08:15:30Z");

    @Test
    void shouldSaveNewVehicle() {
        var escort = vehicle().withId(1L).withMake("Ford").withModel("Escort").withHasOperator(true).withYear(1989).withManufactureDate(testDate).build();

        // Arrange
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(escort);

        // Act
        Result<Vehicle> success = mockVehicleService.createNewVehicle(escort);

        assertThat(success).isEqualTo(Result.ok(escort));

        var result = ResultResponses.toResponse(success);
        var resultBody = result.getBody();

        // Assert
        assertThat(resultBody.equals(escort));
        assertThat(result.getBody()).isEqualTo(escort);

        verify(vehicleRepository).save(argThat(vehicle -> vehicle.getMake().equals("Ford")));
        verify(vehicleRepository, only()).save(escort);
    }

    @Test
    void shouldGetVehicleById() {
        var escort = vehicle().withMake("Ford").withModel("Escort").withHasOperator(true).withYear(1989).withManufactureDate(testDate).build();

        // Arrange
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(escort));

        // Act
        Result<Vehicle> result = mockVehicleService.getVehicleById(1L);

        // Assert
        verify(vehicleRepository, only()).findById(1L);
        assertThat(result).isEqualTo(Result.ok(escort));
    }

    @Test
    void shouldGetAllVehicles() {
        // Arrange
        var escort = vehicle().withMake("Ford").withModel("Escort").withHasOperator(true).withYear(1989).withManufactureDate(testDate).build();
        var viper = vehicle().withMake("Ford").withModel("Viper").withHasOperator(true).withYear(2001).withManufactureDate(testDate).build();
        var vehicles = List.of(escort, viper);
        when(vehicleRepository.findAll()).thenReturn(vehicles);

        // Act
        Result<List<Vehicle>> results = mockVehicleService.getAllVehicles();

        verify(vehicleRepository, only()).findAll();
        assertThat(results).isEqualTo(Result.ok(vehicles));
    }

/*
    @Test
    void shouldSaveAllExercises() {
        // Act
        when(vehicleRepository.saveAll(vehicles)).thenReturn(vehicles);

        List<Vehicle> result = mockVehicleService.saveAllVehicles(vehicles);

        verify(vehicleRepository, only()).saveAll(vehicles);
        assertThat(result).isEqualTo(vehicles);
    }

    @Test
    void shouldDeleteExistingLearningExercise() {
        doNothing().when(vehicleRepository).deleteById(deleteVehicle.getId());
        mockVehicleService.removeVehicleById(deleteVehicle.getId());

        verify(vehicleRepository, times(1)).deleteById(deleteVehicle.getId());
    }
    */
}