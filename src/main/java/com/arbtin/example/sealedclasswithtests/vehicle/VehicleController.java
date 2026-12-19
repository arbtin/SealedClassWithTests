package com.arbtin.example.sealedclasswithtests.vehicle;

import com.arbtin.example.sealedclasswithtests.response.Result;
import com.arbtin.example.sealedclasswithtests.response.ResultResponses;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    // SEALED way
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> createNewVehicle(@RequestBody Vehicle vehicle){
        return ResultResponses.toResponse(vehicleService.createNewVehicle(vehicle));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getVehicleById(@PathVariable Long id) {
            return ResultResponses.toResponse(vehicleService.getVehicleById(id));
    }

    @GetMapping()
    public ResponseEntity<?> getAllVehicles() {
        return ResultResponses.toResponse(vehicleService.getAllVehicles());
    }

    // OLD Way
//    @PostMapping
//    @ResponseStatus(HttpStatus.CREATED)
//    public Vehicle createNewVehicle(@RequestBody Vehicle vehicle) {
//        return vehicleService.createNewVehicle(vehicle);
//    }

    // Update POST using ResponseEntity
//    @PostMapping
//    public ResponseEntity<Vehicle> createNewVehicle(@RequestBody Vehicle vehicle){
//        return new ResponseEntity<>(vehicleOneService.createVehicle(vehicle), HttpStatus.CREATED);
//    }

    @PatchMapping("/{id}")
    public Vehicle updateVehicle(@PathVariable Long id, @RequestBody Vehicle vehicle) {
        return vehicleService.updateVehicle(id, vehicle);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> removeVehicleById(@PathVariable Long id) {
        try {
            vehicleService.removeVehicleById(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}