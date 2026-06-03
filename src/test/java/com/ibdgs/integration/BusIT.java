
import com.ibdgs.exception.ValidationException;
import com.ibdgs.model.Driver;
import com.ibdgs.repository.DriverRepository;
import com.ibdgs.model.Bus;
import com.ibdgs.repository.BusRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.beans.Transient;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BusIT {

    private static Bus newBus(String busID, int capacity, double fuelLevel, String fuelType) {
        return new Bus(busID, capacity, fuelLevel, fuelType);
    }

    @Test
    @DisplayName("IT-B1: valid buses are stored in memory and persisted to the TXT file")
    void validBusesAreStored(@TempDir Path tmp) throws Exception {
        Path file = tmp.resolve("buses.txt");
        BusRepository repo = new BusRepository(file);

        repo.add(newBus("12345678", 50, 75.5, "Diesel"));
        repo.add(newBus("87654321", 40, 60.0, "Hybrid"));

        assertEquals(2, repo.count());
        assertTrue(repo.retrieve("12345678").isPresent());
        assertTrue(repo.retrieve("87654321").isPresent());

        BusRepository reopened = new BusRepository(file);
        assertEquals(2, reopened.count());
        assertEquals(75.5,
                reopened.retrieve("12345678").orElseThrow().getFuelLevel());
        assertEquals(60.0,
                reopened.retrieve("87654321").orElseThrow().getFuelLevel());
        String contents = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(contents.contains("12345678"));
        assertTrue(contents.contains("87654321"));  
    }

    @Test
    @DisplayName("IT-B2: invalid buses (bad format AND duplicate IDs) are rejected and not persisted")
    void invalidBusesAreRejected(@TempDir Path tmp) {
        Path file = tmp.resolve("buses.txt");
        BusRepository repo = new BusRepository(file);

        assertThrows(ValidationException.class, () -> repo.add(newBus(
                "1234567", 50, 75.5, "Diesel")));
        assertThrows(ValidationException.class, () -> repo.add(newBus(
                "123456789", 50, 75.5, "Diesel")));
        assertThrows(ValidationException.class, () -> repo.add(newBus(
                "ABCDEFGH", 50, 75.5, "Diesel")));
        assertThrows(ValidationException.class, () -> repo.add(newBus(
                "12345678", -10, 75.5, "Diesel")));
        assertThrows(ValidationException.class, () -> repo.add(newBus(
                "12345678", 50, -5.0, "Diesel")));
        assertThrows(ValidationException.class, () -> repo.add(newBus(
                "12345678", 50, 75.5, "Water")));

        // Add a valid bus first
        repo.add(newBus("12345678", 50, 75.5, "Diesel"));

        // Then try to add another bus with the same ID
        assertThrows(ValidationException.class, () -> repo.add(newBus(
                "12345678", 40, 60.0, "Hybrid")));

        // Ensure only the valid bus was added
        assertEquals(1, repo.count());
        assertTrue(repo.retrieve("12345678").isPresent());
    }

    @Test
    @DisplayName("IT-B3: an allowed update is persisted to the TXT file")
    void updatesArePersisted(@TempDir Path tmp) {
        Path file = tmp.resolve("buses.txt");   
        BusRepository repo = new BusRepository(file);
        Bus bus = newBus("12345678", 50, 75.5, "Diesel");
        repo.add(bus); 
        bus.setFuelLevel(80.0);
        repo.update(bus);
        BusRepository reopened = new BusRepository(file);
        assertEquals(1, reopened.count());
        assertEquals(80.0,
                reopened.retrieve("12345678").orElseThrow().getFuelLevel());

        String contents = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(contents.contains("12345678"));
        assertTrue(contents.contains("80.0"));  
    }

    @Test
    @DisplayName("Record counts are accurate after additions and updates")
    void recordCountsAreAccurate(@TempDir Path tmp) {
        Path file = tmp.resolve("buses.txt");
        BusRepository repo = new BusRepository(file);
        assertEquals(0, repo.count());
        repo.add(newBus("12345678", 50, 75.5, "Diesel"));
        assertEquals(1, repo.count());
        repo.add(newBus("87654321", 40, 60.0, "Hybrid"));
        assertEquals(2, repo.count());
        Bus bus = repo.retrieve("12345678").orElseThrow();
        bus.setFuelLevel(80.0);
        repo.update(bus);
        assertEquals(2, repo.count());

        //Bad bus must not update count
        Bus badBus = newBus("1234567", 50, 75.5, "Diesel");
        assertThrows(ValidationException.class, () -> repo.add(badBus));
        assertEquals(2, repo.count());

        //Update must not change count
        bus.setFuelLevel(85.0);
        repo.update(bus);
        assertEquals(2, repo.count());
    }




}