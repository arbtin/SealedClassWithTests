package com.arbtin.example.sealedclasswithtests.vehicle;

import com.arbtin.example.sealedclasswithtests.response.Error;
import com.arbtin.example.sealedclasswithtests.response.Result;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;
import java.util.Optional;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    // Using sealed class
    public Result<Vehicle> createNewVehicle(Vehicle vehicle) {
        try {
            Vehicle savedVehicle = vehicleRepository.save(vehicle);
            return Result.ok(savedVehicle);
        } catch (DataAccessException e) {
            return Result.fail(new Error.Repository("Unable to create vehicle."));
        }
    }

    public Result<Vehicle> getVehicleById(Long id) {
        return vehicleRepository.findById(id)
                .<Result<Vehicle>>map(Result::ok)
                .orElseGet(() -> Result.fail(new Error.NotFound("Vehicle " + id + " not found")));
    }

    public Result<List<Vehicle>> getAllVehicles() {
        return Optional.of(vehicleRepository.findAll())
                .filter(list -> !list.isEmpty())
                .map(Result::ok)
                .orElseGet(() -> Result.fail(new Error.NotFound("No Vehicles found.")));
    }

    // OLD way

//    public Vehicle createNewVehicle(Vehicle vehicle) {
//        return vehicleRepository.save(vehicle);
//    }

//    public List<Vehicle> getAllVehicles() {
//        return vehicleRepository.findAll();
//    }

//    public Vehicle getVehicleById(Long id) {
//        return vehicleRepository.findById(id).orElseThrow();
//    }

    public List<Vehicle> saveAllVehicles(List<Vehicle> vehicles) {
        return vehicleRepository.saveAll(vehicles);
    }

    public Vehicle updateVehicle(Long id, Vehicle updatedVehicle) {
        Optional<Vehicle> optionalVehicle = vehicleRepository.findById(id);
        if (optionalVehicle.isPresent()) {
            updatedVehicle.setId(optionalVehicle.get().getId());
            return vehicleRepository.save(updatedVehicle);
        }
        throw new VehicleService.ResourceNotFoundException("Vehicle not found: " + id);
    }

    public void removeVehicleById(Long id) {
        vehicleRepository.deleteById(id);
    }

//    public void removeVehicleById(Long id) {
//        try {
//            vehicleRepository.deleteById(id);
//            //return "deleted";
//        } catch (IllegalArgumentException e) {
//            //return "not found";
//        }
//    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String message) {
            super(message);
        }
    }
}
