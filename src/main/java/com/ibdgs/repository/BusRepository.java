package com.ibdgs.repository;

import com.ibdgs.exception.ValidationException;
import com.ibdgs.model.Driver;
import com.ibdgs.model.Bus;
import com.ibdgs.validator.BusValidator;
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
public class BusRepository {

    private static final String HEADER =
            "# IBDGS Buses - format: busID;capacity;fuelLevel;fuelType";
    private final Path file;
    private final Map<String, Bus> buses = new LinkedHashMap<>();

    public BusRepository(Path file) {
        this.file = file;
        load();
    }


    // CRUD
    public void add(Bus b) {
        BusValidator.validateNewBus(b);
        if (buses.containsKey(b.getBusID())) {
            throw new ValidationException(
                    "B1: busID already exists: " + b.getBusID());
        }
        buses.put(b.getBusID(), b.copy());
        save();
    }

    public void update(String id, Bus updated) {
        Bus existing = buses.get(id);
        if (existing == null) {
            throw new ValidationException("Bus not found: " + id);
        }
        BusValidator.validateUpdate(existing, updated);
        buses.put(id, updated.copy());
        save();
    }

    public Optional<Bus> retrieve(String id) {
        Bus b = buses.get(id);
        return b == null ? Optional.empty() : Optional.of(b.copy());
    }

    public int count() {
        return buses.size();
    }

    public List<Bus> getAllBus() {
        List<Bus> copy = new ArrayList<>();
        for (Bus b : buses.values()) {
            copy.add(b.copy());
        }
        return copy;
    }


}