package com.ibdgs.integration;

import com.ibdgs.exception.ValidationException;
import com.ibdgs.model.Driver;
import com.ibdgs.repository.DriverRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link DriverRepository}.*/
class DriverIT {

    /** Builds a fully-valid driver with the given id and name. */
    private static Driver newDriver(String id, String name) {
        return new Driver(
                id, name, 5, "Heavy",
                "123|Main Street|Melbourne|VIC|Australia",
                "15-06-1980");
    }

    // IT-D1 : valid drivers are stored correctly
    @Test
    @DisplayName("IT-D1: valid drivers are stored in memory and persisted to the TXT file")
    void validDriversAreStored(@TempDir Path tmp) throws Exception {
        Path file = tmp.resolve("drivers.txt");
        DriverRepository repo = new DriverRepository(file);

        repo.add(newDriver("23#@$%XYAB", "John Smith"));
        repo.add(newDriver("33##$$YYZZ", "Jane Doe"));

        assertEquals(2, repo.count());
        assertTrue(repo.retrieve("23#@$%XYAB").isPresent());
        assertTrue(repo.retrieve("33##$$YYZZ").isPresent());

   
        DriverRepository reopened = new DriverRepository(file);
        assertEquals(2, reopened.count());
        assertEquals("John Smith",
                reopened.retrieve("23#@$%XYAB").orElseThrow().getName());

  
        String contents = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(contents.contains("23#@$%XYAB"));
        assertTrue(contents.contains("Jane Doe"));
    }

    // IT-D2 : invalid drivers are rejected
    @Test
    @DisplayName("IT-D2: invalid drivers (bad format AND duplicate IDs) are rejected and not persisted")
    void invalidDriversAreRejected(@TempDir Path tmp) {
        Path file = tmp.resolve("drivers.txt");
        DriverRepository repo = new DriverRepository(file);

        // Bad driverID format (D1)
        Driver bad = newDriver("13##$$YYZZ", "Bad Id");      // starts with '1'
        assertThrows(ValidationException.class, () -> repo.add(bad));

        // Bad birthdate format (D3)
        Driver bad2 = newDriver("23#@$%XYAB", "Bad Date");
        bad2.setBirthdate("1980-06-15");                      // ISO format
        assertThrows(ValidationException.class, () -> repo.add(bad2));

        assertEquals(0, repo.count(), "no records should be persisted after rejections");

        // Now successfully add one driver, then attempt duplicate
        repo.add(newDriver("23#@$%XYAB", "John Smith"));
        Driver dup = newDriver("23#@$%XYAB", "Different Name");
        ValidationException ex = assertThrows(ValidationException.class, () -> repo.add(dup));
        assertTrue(ex.getMessage().contains("already exists"));
        assertEquals(1, repo.count());
    }

    // IT-D3 : updates are persisted correctly
    @Test
    @DisplayName("IT-D3: an allowed update is persisted to the TXT file")
    void updatesArePersisted(@TempDir Path tmp) {
        Path file = tmp.resolve("drivers.txt");
        DriverRepository repo = new DriverRepository(file);

        Driver original = newDriver("23#@$%XYAB", "John Smith");
        repo.add(original);

        // Change address (allowed - D5 only locks driverID and name)
        Driver updated = original.copy();
        updated.setAddress("456|Other Street|Sydney|NSW|Australia");
        updated.setExperienceYears(6);
        repo.update("23#@$%XYAB", updated);

        // Reload from disk and confirm the change persisted
        DriverRepository reopened = new DriverRepository(file);
        Optional<Driver> reloaded = reopened.retrieve("23#@$%XYAB");
        assertTrue(reloaded.isPresent());
        assertEquals("456|Other Street|Sydney|NSW|Australia", reloaded.get().getAddress());
        assertEquals(6, reloaded.get().getExperienceYears());


        Driver illegal = reloaded.get().copy();
        illegal.setName("New Name");
        assertThrows(ValidationException.class,
                () -> reopened.update("23#@$%XYAB", illegal));
    }


    // IT-D4 : record counts are updated correctly
    @Test
    @DisplayName("IT-D4: count() reflects successful adds, ignores rejected adds, and survives reload")
    void countTracksRecordsAcrossOperations(@TempDir Path tmp) {
        Path file = tmp.resolve("drivers.txt");
        DriverRepository repo = new DriverRepository(file);

        assertEquals(0, repo.count());

        repo.add(newDriver("23#@$%XYAB", "Driver 1"));
        repo.add(newDriver("33##$$YYZZ", "Driver 2"));
        repo.add(newDriver("44++__MMNN", "Driver 3"));
        assertEquals(3, repo.count());

        // A rejected add must NOT affect count
        Driver bad = newDriver("23#@$%XYAB", "Duplicate");
        assertThrows(ValidationException.class, () -> repo.add(bad));
        assertEquals(3, repo.count());

        // An update must NOT change count
        Driver upd = newDriver("23#@$%XYAB", "Driver 1");
        upd.setExperienceYears(7);
        repo.update("23#@$%XYAB", upd);
        assertEquals(3, repo.count());

        // Reload and confirm count is still 3
        DriverRepository reopened = new DriverRepository(file);
        assertEquals(3, reopened.count());
        List<Driver> all = reopened.getAll();
        assertEquals(3, all.size());
    }
}
