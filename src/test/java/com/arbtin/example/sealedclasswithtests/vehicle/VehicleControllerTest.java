package com.arbtin.example.sealedclasswithtests.vehicle;

import com.arbtin.example.sealedclasswithtests.response.ApiError;
import com.arbtin.example.sealedclasswithtests.response.Error;
import com.arbtin.example.sealedclasswithtests.response.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Description;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.lang.reflect.ParameterizedType;
import java.time.Instant;
import java.util.List;

import static com.arbtin.example.sealedclasswithtests.vehicle.VehicleBuilder.vehicle;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@WebMvcTest(VehicleController.class)
@AutoConfigureRestTestClient
class VehicleControllerTest {

    private RestTestClient client;

    @MockitoBean
    VehicleService mockVehicleService;

    @Captor
    ArgumentCaptor<Vehicle> captor = ArgumentCaptor.forClass(Vehicle.class);

    Instant testDate = Instant.parse("2021-01-01T08:15:30Z");

    String controllerUrl = "/api/v1/vehicles";

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToController
                (new VehicleController(mockVehicleService)).build();
    }

    @Test
    @DisplayName("it should save a new vehicle")
    void shouldSaveNewVehicle() {
        // Arrange
        var request = vehicle().withMake("Ford").withModel("Escort").withHasOperator(true).withYear(1989).withManufactureDate(testDate).build();
        var savedEscort = vehicle().withId(1L).withMake("Ford").withModel("Escort").withHasOperator(true).withYear(1989).withManufactureDate(testDate).build();

        when(mockVehicleService.createNewVehicle(any(Vehicle.class))).thenReturn(Result.ok(savedEscort));

        // Act
        Vehicle success = client.post()
                .uri(controllerUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is2xxSuccessful()
                .expectBody(Vehicle.class)
                .returnResult()
                .getResponseBody();

        // Assert
        assertNotNull(success);
        assertEquals(success.getId(), savedEscort.getId());
        assertEquals(success.getMake(), savedEscort.getMake());
        // ... add all the other properties to test
        verify(mockVehicleService, times(1)).createNewVehicle(argThat(item ->
                "Ford".equals(item.getMake())));
        // other properties can be validated
    }

    @Test
    @DisplayName("it should save a new vehicle with captor compare")
    void shouldSaveNewVehicleUsingCaptor() throws Exception {
        // Arrange
        var request = vehicle().withMake("Ford").withModel("Escort").withHasOperator(true).withYear(1989).withManufactureDate(testDate).build();
        var savedEscort = vehicle().withId(1L).withMake("Ford").withModel("Escort").withHasOperator(true).withYear(1989).withManufactureDate(testDate).build();

        // Act
        when(mockVehicleService.createNewVehicle(any(Vehicle.class))).thenReturn(Result.ok(savedEscort));

        Vehicle success = client.post()
                .uri(controllerUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is2xxSuccessful()
                .expectBody(Vehicle.class)
                .returnResult()
                .getResponseBody();

        // Assert
        verify(mockVehicleService, only()).createNewVehicle(captor.capture());
        assertThat(captor.getValue()).usingRecursiveComparison().ignoringFields("id").isEqualTo(savedEscort);

        verify(mockVehicleService, times(1)).createNewVehicle(argThat(item -> "Escort".equals(item.getModel())));
    }

    @Test
    @DisplayName("it should NOT save a new vehicle then return an invalid error")
    void shouldNotSaveNewVehicleThenReturnInvalidError() {
        // Arrange
        var request = vehicle().withMake("Ford").withModel("Escort").withHasOperator(true).withYear(1989).withManufactureDate(testDate).build();

        when(mockVehicleService.createNewVehicle(any(Vehicle.class))).thenReturn(Result.fail(new com.arbtin.example.sealedclasswithtests.response.Error.Repository("Not able to save new vehicle")));

        // Act
        EntityExchangeResult<String> fail = client.post()
                .uri(controllerUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is5xxServerError()
                .expectBody(String.class)
                .returnResult();

        //  //OR
        //  ..expectBody(ApiError.class)
        //  .value(error -> {
        //        assertEquals("INVALID_QUANTITY", error.code());
        //        assertTrue(error.message().contains("must be greater than 0"));
        //    });

        // Assert
        assertThat(fail.getStatus().value()).isEqualTo(500);
        // ... add all the other properties to test
        // This should not work?
        verify(mockVehicleService, times(1)).createNewVehicle(argThat(item ->
                "Ford".equals(item.getMake())));

        assertThat(fail.getResponseBody()).contains("Internal error");
    }

    @Test
    @DisplayName("it should NOT save a new vehicle and return validation error")
    void shouldNotSaveNewVehicleAndReturnValidationError() {
        // Arrange
        var request = vehicle().build();

        when(mockVehicleService.createNewVehicle(any(Vehicle.class))).thenReturn(Result.fail(new Error.Validation("Missing data is required")));

        // Act
        EntityExchangeResult<ApiError> fail = client.post()
                .uri(controllerUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is4xxClientError()
                .expectBody(ApiError.class)
                .returnResult();

        //  // Example
        //  ..expectBody(ApiError.class)
        //  .value(error -> {
        //        assertEquals("INVALID_QUANTITY", error.code());
        //        assertTrue(error.message().contains("must be greater than 0"));
        //    });

        // Assert
        assertThat(fail.getStatus().value()).isEqualTo(400);
        assertEquals("Missing data is required", fail.getResponseBody().message());
        // OR
        assertThat(fail.getResponseBody().message()).isEqualTo("Missing data is required");

        verify(mockVehicleService, only()).createNewVehicle(any());
    }

    @Test
    @DisplayName("it should NOT save a new vehicle with an id")
    void shouldNotSaveNewVehicleWithAnId() {
        // Arrange
        var request = vehicle().withId(1L).withMake("Ford").withModel("Escort").withHasOperator(true).withYear(1989).withManufactureDate(testDate).build();

        when(mockVehicleService.createNewVehicle(any(Vehicle.class))).thenReturn(Result.fail(new Error.Unexpected("Missing data is required")));

        // Act
        EntityExchangeResult<ApiError> fail = client.post()
                .uri(controllerUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is5xxServerError()
                .returnResult(ApiError.class);

        // Assert
        assertThat(fail.getStatus().value()).isEqualTo(500);
        assertEquals("Internal error", fail.getResponseBody().message());
        // OR
        assertThat(fail.getResponseBody().message()).isEqualTo("Internal error");

        verify(mockVehicleService, only()).createNewVehicle(any());
    }

    @Test
    @DisplayName("it should find vehicle by id")
    void shouldFindVehicleById() throws Exception {
        var escort = vehicle().withId(1L).withMake("Ford").withModel("Escort").withHasOperator(true).withYear(1989).withManufactureDate(testDate).build();
        // Arrange
        when(mockVehicleService.getVehicleById(1L)).thenReturn(Result.ok(escort));

        // Act
        Vehicle success = client.get()
                .uri(controllerUrl + "/" + escort.getId())
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is2xxSuccessful()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(Vehicle.class)
                .returnResult()
                .getResponseBody();

        assertThat(success).usingRecursiveComparison().isEqualTo(escort);

        verify(mockVehicleService, times(1)).getVehicleById(success.getId());
    }

    @Test
    @DisplayName("it should NOT find vehicle by id and return error not found")
    void shouldNotFindVehicleByIdAndReturnNotFound() {
        // Arrange
        when(mockVehicleService.getVehicleById(999L)).thenReturn(Result.fail(new Error.NotFound("Vehicle 999 not found")));

        // Act
        EntityExchangeResult<ApiError> fail = client.get()
                .uri(controllerUrl + "/999")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound()
                .returnResult(ApiError.class);

        // Assert
        assertThat(fail.getStatus().value()).isEqualTo(404);
        assertEquals("Vehicle 999 not found", fail.getResponseBody().message());
        // OR
        assertThat(fail.getResponseBody().message()).isEqualTo("Vehicle 999 not found");

        verify(mockVehicleService, only()).getVehicleById(any());
    }

    @Test
    @DisplayName("it should NOT find vehicle by id and return validation error")
    void shouldNotFindVehicleByIdAndReturnValidation() {
        // Act
        EntityExchangeResult<ApiError> fail = client.get()
                .uri(controllerUrl + "/abc")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is4xxClientError()
                .expectBody(ApiError.class)
                .returnResult();

        // Assert
        verifyNoInteractions(mockVehicleService);
        assertThat(fail.getStatus().value()).isEqualTo(400);

        assertNull(fail.getResponseBody());
    }

    @Test
    @DisplayName("it should find all vehicles")
    void shouldFindAllVehicles() throws Exception {
        // Arrange
        var escort = vehicle().withId(1L).withMake("Ford").withModel("Escort").withHasOperator(true).withYear(1989).withManufactureDate(testDate).build();
        var viper = vehicle().withId(2L).withMake("Dodge").withModel("Viper").withHasOperator(false).withYear(1999).withManufactureDate(testDate).build();

        var garage = List.of(escort, viper);
        when(mockVehicleService.getAllVehicles()).thenReturn(Result.ok(garage));

        // Act
        List<Vehicle> success = client.get()
                .uri(controllerUrl)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is2xxSuccessful()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(new ParameterizedTypeReference<List<Vehicle>>() {})
                .returnResult()
                .getResponseBody();

        assertThat(success).usingRecursiveComparison().isEqualTo(garage);

        verify(mockVehicleService, times(1)).getAllVehicles();
    }

    @Test
    @DisplayName("it should NOT find any vehicles and return empty set")
    void shouldNotFindAnyVehicles() {
        // Arrange
        when(mockVehicleService.getAllVehicles()).thenReturn(Result.ok(List.of()));

        // Act
        List<Vehicle> empty = client.get()
                .uri(controllerUrl)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is2xxSuccessful()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(new ParameterizedTypeReference<List<Vehicle>>() {})
                .returnResult()
                .getResponseBody();

        // Assert
        assertThat(empty).hasSize(0);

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
    void shouldDeleteVehicleById() throws Exception {
//        // Act
//        mockMvc.perform(delete("/api/v1/vehicles/{id}", 3)
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(jsonMapper.writeValueAsString(1L)))
//                // result matchers
//                .andExpect(status().isNoContent())
//                .andDo(print());
//
//        // Assert
//        verify(mockVehicleService, times(1)).removeVehicleById(3L);
    }
}