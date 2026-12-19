package com.arbtin.example.sealedclasswithtests.vehicle;

import com.arbtin.example.sealedclasswithtests.response.Result;
import com.arbtin.example.sealedclasswithtests.response.ResultResponses;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static com.arbtin.example.sealedclasswithtests.vehicle.VehicleBuilder.vehicle;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VehicleController.class)
class VehicleControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    VehicleService mockVehicleService;

    @Captor
    ArgumentCaptor<Vehicle> captor = ArgumentCaptor.forClass(Vehicle.class);

    Instant testDate = Instant.parse("2021-01-01T08:15:30Z");

    @Test
    void shouldSaveNewVehicle() throws Exception {
        // Arrange
        var escort = vehicle().build();

        when(mockVehicleService.createNewVehicle(any(Vehicle.class))).thenReturn(Result.ok(escort));

        // Act
        mockMvc.perform(post("/api/v1/vehicless")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(escort)))
                // result matchers
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.exercise").value(matchesPattern("Learn about.*request/response")))
                .andExpect(jsonPath("$.activity").value(containsString("Learn how to")))
                .andExpect(jsonPath("$.order").value(1))
                .andExpect(jsonPath("$.isCompleted").value(false))
                .andDo(print());

        // Assert
        verify(mockVehicleService, times(1)).createNewVehicle(any(Vehicle.class));
    }

    @Test
    void shouldSaveNewVehicleUsingCaptor() throws Exception {
        var escort = vehicle().withMake("Ford").withModel("Escort").withHasOperator(true).withYear(1989).withManufactureDate(testDate).build();
        // Act
        mockMvc.perform(post("/api/v1/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(escort)))
                // result matchers
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.exercise").value(matchesPattern("Learn about.*request/response")))
                .andExpect(jsonPath("$.activity").value(containsString("Learn how to")))
                .andExpect(jsonPath("$.order").value(1))
                .andExpect(jsonPath("$.isCompleted").value(false))
                .andDo(print()
                );

        // Assert
        verify(mockVehicleService, only()).createNewVehicle(captor.capture());
        assertThat(captor.getValue()).usingRecursiveComparison().isEqualTo(escort);

        verify(mockVehicleService, only()).createNewVehicle(escort);
    }

    @Test
    void shouldFindAllVehicles() throws Exception {
        var vehicles = List.of(vehicle().build(),  vehicle().build());

        when(mockVehicleService.getAllVehicles()).thenReturn(Result.ok(vehicles));

        MvcResult results = mockMvc.perform(get("/api/v1/vehicles")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andReturn();

        // Deserialize JSON response into List<Vehicle>
        String jsonResponse = results.getResponse().getContentAsString();
        List<Vehicle> responseVehicles = jsonMapper.readValue(
                jsonResponse,
                new TypeReference<List<Vehicle>>() {
                }
        );

        //assertThat(results).usingRecursiveAssertion().isEqualTo(tasks);

        verify(mockVehicleService, times(1)).getAllVehicles();
        verify(mockVehicleService, only()).getAllVehicles();
    }

    @Test
    void shouldSaveAllVehicles() {
        /*
            Arguement Captor for List
        */
//        ArgumentCaptor<List<Vehicle>> captorAll = ArgumentCaptor.forClass(List.class);
//
//        mockVehicleService.saveAllVehicles(captorAll.capture()); // method under test
//
//        verify(mockVehicleService).findAllVehicles(captorAll.capture());
//
//        List<Vehicle> result = captorAll.getAllValues();
//
//        assertThat(result)
//                .hasSize(2)
//                .extracting(Vehicle::getId)
//                .containsExactly(1L, 2L);
    }

    @Test
    void shouldFindVehicleById() throws Exception {
        var escort = vehicle().withMake("Ford").withModel("Escort").withHasOperator(true).withYear(1989).withManufactureDate(testDate).build();
        when(mockVehicleService.getVehicleById(1L)).thenReturn(Result.ok(escort));

        String learningExerciseJson = jsonMapper.writeValueAsString(escort);

        mockMvc.perform(get("/api/v1/vehicles/1"))
                // result matchers
                .andExpect(status().isOk())
                .andExpect(content().json(learningExerciseJson));

//        verify(mockVehicleService).getAllVehicles(captors.capture());
//        verify(mockVehicleService).getAllVehicles(captor.capture());
//        assertThat(captor.getAllValues()).usingRecursiveComparison().isEqualTo(learningExercisses);
        verify(mockVehicleService, only()).getVehicleById(1L);

    }

    @Test
    void shouldDeleteVehicleById() throws Exception {
        // Act
        mockMvc.perform(delete("/api/v1/vehicles/{id}", 3)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(1L)))
                // result matchers
                .andExpect(status().isNoContent())
                .andDo(print());

        // Assert
        verify(mockVehicleService, times(1)).removeVehicleById(3L);
    }
}