package com.ibdgs.validator;

import com.ibdgs.exception.ValidationException;
import com.ibdgs.model.Bus;

import java.time.LocalDate;

import java.util.Set;

/** Validator that enforces conditions as outlined in assessment spec
 * B1: ID Must be unique
 *    - 8 Chars, all digits
 * B2: Capacity cannot increasae during operations, can decrease
 * B3: Drivers > 50 years cannot drive buses capacity > 50
 * B4: Only drivers with > 5 years experience can drive "electric" type buses
 * B5: Only Drivers with "Heavy" or "PublicTransport" license can drive "Hybrid" and "Electric" type buses
 * 
 **/

public final class BusValidator {

    public static final Set<String> ALLOWED_FUEL_TYPES =
            Set.of("Diesel", "Hybrid", "Electric");

    private BusValidator() { /* utility class */ }

    // B1: ID format
    public static void validateBusID(String id) {
        if (id == null || id.length() != 8) {
            throw new ValidationException("B1: busID must be exactly 8 characters");
        }
        for (int i = 0; i < 8; i++) {
            char c = id.charAt(i);
            if (!Character.isDigit(c)) {
                throw new ValidationException("B1: busID must contain only digits");
            }
        }
    }

    // B2: Capacity cannot increase during update
    public static void validateCapacityUpdate(int existing, int updated) {
        if (updated > existing) {
            throw new ValidationException(
                    "B2: capacity cannot increase during update (existing: " + existing + ", updated: " + updated + ")");
        }
    }

    // B3: Drivers > 50 years cannot drive buses capacity > 50
    public static void validateDriverAgeCapacity(LocalDate birthdate, int capacity) {
        int age = LocalDate.now().getYear() - birthdate.getYear();
        if (age > 50 && capacity > 50) {
            throw new ValidationException(
                    "B3: drivers over 50 years old cannot drive buses with capacity greater than 50 (age: " + age + ", capacity: " + capacity + ")");
        }
    }

    // B4: Only drivers with > 5 years experience can drive "electric" type buses
    public static void validateDriverExperienceForElectric(int experienceYears, String fuelType) {
        if ("Electric".equalsIgnoreCase(fuelType) && experienceYears <= 5) {
            throw new ValidationException(
                    "B4: only drivers with more than 5 years of experience can drive electric buses (experienceYears: " + experienceYears + ", fuelType: " + fuelType + ")");
        }
    }

    // B5: Only Drivers with "Heavy" or "PublicTransport" license can drive "Hybrid" and "Electric" type buses
    public static void validateDriverLicenseForFuelType(String licenseType, String fuelType) {
        if (("Hybrid".equalsIgnoreCase(fuelType) || "Electric".equalsIgnoreCase(fuelType)) &&
                !("Heavy".equalsIgnoreCase(licenseType) || "PublicTransport".equalsIgnoreCase(licenseType))) {
            throw new ValidationException(
                    "B5: only drivers with Heavy or PublicTransport license can drive Hybrid and Electric buses (licenseType: " + licenseType + ", fuelType: " + fuelType + ")");
        }
    }

    // Combines all classes for new bus creation

    public static void validateNewBus(Bus b) {
        validateBusID(b.getBusID());
        if (b.getCapacity() <= 0) {
            throw new ValidationException("Capacity must be positive");
        }
        if (b.getFuelLevel() < 0) {
            throw new ValidationException("Fuel level cannot be negative");
        }
        if (!ALLOWED_FUEL_TYPES.contains(b.getFuelType())) {
            throw new ValidationException(
                    "Invalid fuel type: " + b.getFuelType() + ". Allowed types: " + ALLOWED_FUEL_TYPES);
        }
        
    }

    public static void validateUpdate(Bus existing, Bus updated) {
        if (!existing.getBusID().equals(updated.getBusID())) {
            throw new ValidationException("B1: busID cannot be changed during update");
        }
        validateCapacityUpdate(existing.getCapacity(), updated.getCapacity());
        if (existing.getCapacity() < updated.getCapacity()) {
            throw new ValidationException("B2: capacity cannot increase during update");
        }
        if (updated.getFuelLevel() < 0) {
            throw new ValidationException("Fuel level cannot be negative");
        }
        if (!ALLOWED_FUEL_TYPES.contains(updated.getFuelType())) {
            throw new ValidationException(
                    "Invalid fuel type: " + updated.getFuelType() + ". Allowed types: " + ALLOWED_FUEL_TYPES);
        }
    }
}

