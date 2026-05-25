package com.ibdgs.validator;

import com.ibdgs.exception.ValidationException;
import com.ibdgs.model.Driver;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Set;

/**
 * Stateless validator that enforces conditions D1 through D5 from the
 * Assessment specification:
 * <ul>
 *   <li>D1 - Driver ID format (length, digit prefix, special chars, letter suffix)</li>
 *   <li>D2 - Address format (Street Number|Street Name|City|State|Country)</li>
 *   <li>D3 - Birthdate format (DD-MM-YYYY) and validity</li>
 *   <li>D4 - License update restriction for experienced drivers (&gt;10 years)</li>
 *   <li>D5 - Immutable fields on update (driverID, name)</li>
 * </ul>
 * Uniqueness (also part of D1) is enforced by the repository layer, not here,
 * because uniqueness depends on the stored data set.
 */
public final class DriverValidator {

    /** Allowed license categories per Assessment 2 model. */
    public static final Set<String> ALLOWED_LICENSES =
            Set.of("Light", "Medium", "Heavy", "PublicTransport");

    /** Strict DD-MM-YYYY parser — rejects e.g. 30-02-2000. */
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private DriverValidator() { /* utility class */ }

    // D1: Driver ID format
    public static void validateDriverID(String id) {
        if (id == null || id.length() != 10) {
            throw new ValidationException("D1: driverID must be exactly 10 characters");
        }
        // First two chars: digits 2-9
        for (int i = 0; i < 2; i++) {
            char c = id.charAt(i);
            if (c < '2' || c > '9') {
                throw new ValidationException(
                        "D1: first two characters of driverID must be digits 2-9");
            }
        }
       
        int specials = 0;
        for (int i = 2; i < 8; i++) {
            char c = id.charAt(i);
            if (!Character.isLetterOrDigit(c)) {
                specials++;
            }
        }
        if (specials < 2) {
            throw new ValidationException(
                    "D1: driverID must contain at least 2 special characters in positions 3-8");
        }
        // Last two chars: uppercase A-Z
        for (int i = 8; i < 10; i++) {
            char c = id.charAt(i);
            if (c < 'A' || c > 'Z') {
                throw new ValidationException(
                        "D1: last two characters of driverID must be uppercase letters A-Z");
            }
        }
    }

    // D2: Address format

    public static void validateAddress(String address) {
        if (address == null) {
            throw new ValidationException("D2: address must not be null");
        }
        // Use -1 limit so trailing empty parts are preserved
        String[] parts = address.split("\\|", -1);
        if (parts.length != 5) {
            throw new ValidationException(
                    "D2: address must follow Street Number|Street Name|City|State|Country");
        }
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].trim().isEmpty()) {
                throw new ValidationException("D2: address part " + (i + 1) + " is empty");
            }
        }
        // Street number must be a positive integer
        try {
            int streetNum = Integer.parseInt(parts[0].trim());
            if (streetNum <= 0) {
                throw new ValidationException("D2: street number must be positive");
            }
        } catch (NumberFormatException e) {
            throw new ValidationException("D2: street number must be a positive integer");
        }
    }

    // ------------------------------------------------------------------
    // D3: Birthdate format
    // ------------------------------------------------------------------

    /**
     * Validates the birthdate is in DD-MM-YYYY format, is a real calendar
     * date, and is not in the future.
     */
    public static void validateBirthdate(String birthdate) {
        if (birthdate == null || !birthdate.matches("\\d{2}-\\d{2}-\\d{4}")) {
            throw new ValidationException("D3: birthdate must be in DD-MM-YYYY format");
        }
        try {
            LocalDate parsed = LocalDate.parse(birthdate, DATE_FMT);
            if (parsed.isAfter(LocalDate.now())) {
                throw new ValidationException("D3: birthdate cannot be in the future");
            }
        } catch (Exception e) {
            if (e instanceof ValidationException) throw (ValidationException) e;
            throw new ValidationException("D3: birthdate is not a valid calendar date");
        }
    }

    /** Combined: validates the whole driver for new-record creation. */
    public static void validateNewDriver(Driver d) {
        if (d == null) throw new ValidationException("Driver must not be null");
        validateDriverID(d.getDriverID());
        if (d.getName() == null || d.getName().trim().isEmpty()) {
            throw new ValidationException("Driver name must not be empty");
        }
        if (d.getExperienceYears() < 0) {
            throw new ValidationException("Driver experience years must not be negative");
        }
        if (!ALLOWED_LICENSES.contains(d.getLicenseType())) {
            throw new ValidationException(
                    "Driver licenseType must be one of " + ALLOWED_LICENSES);
        }
        validateAddress(d.getAddress());
        validateBirthdate(d.getBirthdate());
    }


    // D4 & D5: Update restrictions
    public static void validateUpdate(Driver oldDriver, Driver newDriver) {
        if (oldDriver == null || newDriver == null) {
            throw new ValidationException("Update requires both old and new driver");
        }
        // D5: immutable fields
        if (!java.util.Objects.equals(oldDriver.getDriverID(), newDriver.getDriverID())) {
            throw new ValidationException("D5: driverID cannot be modified on update");
        }
        if (!java.util.Objects.equals(oldDriver.getName(), newDriver.getName())) {
            throw new ValidationException("D5: name cannot be modified on update");
        }
        // D4: license restriction for experienced drivers
        if (oldDriver.getExperienceYears() > 10
                && !java.util.Objects.equals(
                        oldDriver.getLicenseType(), newDriver.getLicenseType())) {
            throw new ValidationException(
                    "D4: licenseType cannot change for drivers with more than 10 years experience");
        }
        // Re-validate the rest of the format on the new payload
        if (newDriver.getExperienceYears() < 0) {
            throw new ValidationException("Driver experience years must not be negative");
        }
        if (!ALLOWED_LICENSES.contains(newDriver.getLicenseType())) {
            throw new ValidationException(
                    "Driver licenseType must be one of " + ALLOWED_LICENSES);
        }
        validateAddress(newDriver.getAddress());
        validateBirthdate(newDriver.getBirthdate());
    }
}
