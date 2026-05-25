package com.ibdgs.repository;

import com.ibdgs.exception.ValidationException;
import com.ibdgs.model.Driver;
import com.ibdgs.validator.DriverValidator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * File-backed repository for Driver objects.
 * <p>The repository loads all records into memory on construction, applies
 * mutations to the in-memory map, and rewrites the entire file on every
 * mutation. This is appropriate for the assignment's scale; it is not a
 * production-quality strategy for millions of records.
*/
public class DriverRepository {

    private static final String HEADER =
            "# IBDGS Drivers - format: driverID;name;experienceYears;licenseType;address;birthdate";

    private final Path file;
    private final Map<String, Driver> drivers = new LinkedHashMap<>();

    public DriverRepository(Path file) {
        this.file = file;
        load();
    }

    // CRUD
    public void add(Driver d) {
        DriverValidator.validateNewDriver(d);
        if (drivers.containsKey(d.getDriverID())) {
            throw new ValidationException(
                    "D1: driverID already exists: " + d.getDriverID());
        }
        drivers.put(d.getDriverID(), d.copy());
        save();
    }

    public void update(String id, Driver updated) {
        Driver existing = drivers.get(id);
        if (existing == null) {
            throw new ValidationException("Driver not found: " + id);
        }
        DriverValidator.validateUpdate(existing, updated);
        drivers.put(id, updated.copy());
        save();
    }

    public Optional<Driver> retrieve(String id) {
        Driver d = drivers.get(id);
        return d == null ? Optional.empty() : Optional.of(d.copy());
    }

    public int count() {
        return drivers.size();
    }

    public List<Driver> getAll() {
        List<Driver> copy = new ArrayList<>();
        for (Driver d : drivers.values()) copy.add(d.copy());
        return copy;
    }

    // Persistence
    private void load() {
        drivers.clear();
        if (!Files.exists(file)) return;
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (String raw : lines) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                Driver d = parseLine(line);
                drivers.put(d.getDriverID(), d);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load drivers from " + file, e);
        }
    }

    /** Rewrites the entire file (header + all records). */
    private void save() {
        try {
            List<String> lines = new ArrayList<>();
            lines.add(HEADER);
            for (Driver d : drivers.values()) {
                lines.add(serialize(d));
            }
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save drivers to " + file, e);
        }
    }

    static String serialize(Driver d) {
        return String.join(";",
                d.getDriverID(),
                d.getName(),
                Integer.toString(d.getExperienceYears()),
                d.getLicenseType(),
                d.getAddress(),
                d.getBirthdate());
    }

    static Driver parseLine(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length != 6) {
            throw new RuntimeException("Malformed driver line: " + line);
        }
        return new Driver(
                parts[0],
                parts[1],
                Integer.parseInt(parts[2]),
                parts[3],
                parts[4],
                parts[5]);
    }
}
