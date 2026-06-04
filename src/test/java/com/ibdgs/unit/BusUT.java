package com.ibdgs.unit;

import com.ibdgs.exception.ValidationException;
import com.ibdgs.model.Driver;
import com.ibdgs.validator.DriverValidator;
import com.ibdgs.model.Bus;
import com.ibdgs.validator.BusValidator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions;

import java.beans.Transient;

class BusUT{
    private static Driver validDriver() {
        return new Driver(
                "23#@$%XYAB",                                   
                "John Smith",
                5,
                "Heavy",
                "123|Main Street|Melbourne|VIC|Australia",        
                "15-06-1980"                                     
        )

    private static Bus validBus()   {
        return new Bus(
            "12345678",
            55,
            80,
            "Diesel",
            "23#@$%XYAB");
    }

    class B1 {
        @Test
        @DisplayName("B1.1 normal: valid 8-digit bus ID accepted")
        void validBusIdAccepted() {
            assertDoesNotThrow(() -> BusValidator.validateBusID("12345678"));
        }

        @Test
        @DisplayName("B1.2 invalid: bus ID shorter than 8 digits rejected")
        void shortBusIdRejected() {
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> BusValidator.validateBusID("1234567"));   // 7 digits
            assertTrue(ex.getMessage().startsWith("B1"));
        }

        @Test
        @DisplayName("B1.3 existing bus ID rejected")
        void duplicateBusIdRejected() {
            BusRepository repo = new BusRepository();
            repo.add(validBus());
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> repo.add(validBus()));   // same bus added again
            assertTrue(ex.getMessage().contains("already exists"));
        }

        @Test
        @DisplayName("B1.4 invalid: bus ID with non-digit characters rejected")
        void nonDigitBusIdRejected() {
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> BusValidator.validateBusID("1234ABCD"));
            assertTrue(ex.getMessage().contains("must be exactly 8 digits"));
        }
    }

    class B2{
        @Test
        @DisplayName("B2.1 Bus capacity is decreased in updateBus()")
        void busCapacityDecreased() {
            BusRepository repo = new BusRepository();
            Bus bus = validBus();
            repo.add(bus);
            bus.setCapacity(30);  // decrease capacity
            assertDoesNotThrow(() -> repo.updateBus(bus));
            assertEquals(30, repo.retrieve(bus.getBusID()).orElseThrow().getCapacity());
        }

        @Test
        @DisplayName("B2.2 Bus capacity is increased in updateBus()")
        void busCapacityIncreased() {
            BusRepository repo = new BusRepository();
            Bus bus = validBus();
            repo.add(bus);
            bus.setCapacity(50);  // increase capacity
            assertDoesNotThrow(() -> repo.updateBus(bus));
            assertEquals(50, repo.retrieve(bus.getBusID()).orElseThrow().getCapacity());
        }

        @Test
        @DisplayName("B2.3 Bus capacity is unchanged in updateBus()")
        void busCapacityUnchanged() {
            BusRepository repo = new BusRepository();
            Bus bus = validBus();
            repo.add(bus);

            assertDoesNotThrow(() -> repo.updateBus(bus));  // capacity unchanged
            assertEquals(40, repo.retrieve(bus.getBusID()).orElseThrow().getCapacity());
        }


    }

    class b3 {
        @Test
        @DisplayName("B3.1 driver over 50 years old assigned to bus capacity > 50 rejected")
        void driverOver50AssignedToBusCapacityRejected() {
            BusRepository repo = new BusRepository();
            Bus bus = validBus();
            repo.add(bus);

            Driver driver = validDriver();
            driver.setAge(55);  // driver over 50

            ValidationException ex = assertThrows(ValidationException.class,
                    () -> repo.assignDriver(bus.getBusID(), driver.getDriverID()));
            assertTrue(ex.getMessage().contains("driver over 50 years old cannot be assigned to a bus with capacity > 50"));
        }

        @Test
        @DisplayName("B3.2 driver 50 years old assigned to bus capacity < 50 accepted")
        void driver50AssignedToBusCapacityAccepted() {
            BusRepository repo = new BusRepository();
            Bus bus = validBus();
            bus.setCapacity(45);  // capacity < 50
            repo.add(bus);  

            Driver driver = validDriver();
            driver.setAge(55);  // driver over 50 but bus capacity < 50
            assertDoesNotThrow(() -> repo.assignDriver(bus.getBusID(), driver.getDriverID()));
        }

        @test
        @DisplayName("B3.3 driver under 50 years old assigned to bus capacity > 50 accepted")
        void driverUnder50AssignedToBusCapacityAccepted() {
            BusRepository repo = new BusRepository();
            Bus bus = validBus();
            repo.add(bus); 

            Driver driver = validDriver();
            driver.setAge(45);  // driver under 50
            assertDoesNotThrow(() -> repo.assignDriver(bus.getBusID(), driver.getDriverID()));
        }


    }

    class b4    {
        @Test
        @DisplayName("B4.1 Driver >= 5 years experience can be assigned to any bus")
        void driverWith5YearsExperienceAssignedToAnyBus() {
            BusRepository repo = new BusRepository();
            Bus bus = validBus();
            repo.add(bus);

            Driver driver = validDriver();
            driver.setExperience(5);  // driver with 5 years experience
            assertDoesNotThrow(() -> repo.assignDriver(bus.getBusID(), driver.getDriverID()));
        }

        @Test
        @DisplayName("B4.2 Driver with < 5 years experience cannot be assigned to Electric type bus")
        void driverWithLessThan5YearsExperienceCannotBeAssignedToElectricBus() {
            BusRepository repo = new BusRepository();
            Bus bus = validBus();
            bus.setType("Electric");  // Electric type bus
            repo.add(bus);

            Driver driver = validDriver();
            driver.setExperience(3);  // driver with less than 5 years experience
            ValidationException ex = assertThrows(ValidationException.class, () -> repo.assignDriver(bus.getBusID(), driver.getDriverID()));
            assertTrue(ex.getMessage().contains("driver with less than 5 years experience cannot be assigned to an Electric type bus"));
        }

        @Test
        @DisplayName("B4.3 Driver with < 5 years experience can be assigned to Diesel type bus")
        void driverWithLessThan5YearsExperienceCanBeAssignedToDieselBus() {
            BusRepository repo = new BusRepository();
            Bus bus = validBus();
            bus.setType("Diesel");  // Diesel type bus
            repo.add(bus);

            Driver driver = validDriver();
            driver.setExperience(3);  // driver with less than 5 years experience
            assertDoesNotThrow(() -> repo.assignDriver(bus.getBusID(), driver.getDriverID()));
        }

    }

    class b5{
        @Test
        @DisplayName("B5.1 Driver with medium license rejected from being assigned Hybrid bus")
        void driverWithMediumLicenseRejectedFromBeingAssignedHybridBus() {
            BusRepository repo = new BusRepository();
            Bus bus = validBus();
            bus.setType("Hybrid");  // Hybrid type bus
            repo.add(bus);

            Driver driver = validDriver();
            driver.setLicense("Medium");  // driver with medium license
            ValidationException ex = assertThrows(ValidationException.class, () -> repo.assignDriver(bus.getBusID(), driver.getDriverID()));
            assertTrue(ex.getMessage().contains("driver with medium license cannot be assigned to a Hybrid type bus"));
        }

        @Test
        @DisplayName("B5.2 Driver with Medium license can be assigned to Diesel bus")
        void driverWithMediumLicenseCanBeAssignedToDieselBus() {
            BusRepository repo = new BusRepository();
            Bus bus = validBus();
            bus.setType("Diesel");  // Diesel type bus
            repo.add(bus);

            Driver driver = validDriver();
            driver.setLicense("Medium");  // driver with medium license
            assertDoesNotThrow(() -> repo.assignDriver(bus.getBusID(), driver.getDriverID()));
        }

        @Test
        @DisplayName("B5.3 Driver with public transport license can be assigned to Hybrid bus")
        void driverWithPublicTransportLicenseCanBeAssignedToHybridBus() {
            BusRepository repo = new BusRepository();
            Bus bus = validBus();
            bus.setType("Hybrid");  // Hybrid type bus
            repo.add(bus);

            Driver driver = validDriver();
            driver.setLicense("Public Transport");  // driver with public transport license
            assertDoesNotThrow(() -> repo.assignDriver(bus.getBusID(), driver.getDriverID()));
        }

    }

}