package com.ibdgs.unit;

import com.ibdgs.exception.ValidationException;
import com.ibdgs.validator.BusValidator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BusUT {

    @Nested
    @DisplayName("B1: Bus ID format")
    class B1 {
        @Test
        @DisplayName("B1.1 normal: valid 8-digit bus ID accepted")
        void validBusIdAccepted() {
            assertDoesNotThrow(() -> BusValidator.validateBusID("12345678"));
        }

        @Test
        @DisplayName("B1.2 invalid: shorter than 8 digits rejected")
        void shortBusIdRejected() {
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> BusValidator.validateBusID("1234567"));
            assertTrue(ex.getMessage().startsWith("B1"));
        }

        @Test
        @DisplayName("B1.3 edge: longer than 8 digits rejected")
        void longBusIdRejected() {
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> BusValidator.validateBusID("123456789"));
            assertTrue(ex.getMessage().startsWith("B1"));
        }

        @Test
        @DisplayName("B1.4 invalid: non-digit characters rejected")
        void nonDigitBusIdRejected() {
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> BusValidator.validateBusID("1234ABCD"));
            assertTrue(ex.getMessage().startsWith("B1"));
        }
    }

    @Nested
    @DisplayName("B2: Capacity cannot increase on update")
    class B2 {
        @Test
        @DisplayName("B2.1 normal: capacity decrease allowed")
        void capacityDecreaseAllowed() {
            assertDoesNotThrow(() -> BusValidator.validateCapacityUpdate(50, 30));
        }

        @Test
        @DisplayName("B2.2 edge: unchanged capacity allowed")
        void capacityUnchangedAllowed() {
            assertDoesNotThrow(() -> BusValidator.validateCapacityUpdate(50, 50));
        }

        @Test
        @DisplayName("B2.3 invalid: capacity increase rejected")
        void capacityIncreaseRejected() {
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> BusValidator.validateCapacityUpdate(50, 60));
            assertTrue(ex.getMessage().startsWith("B2"));
        }
    }

    @Nested
    @DisplayName("B3: Driver age vs bus capacity")
    class B3 {
        @Test
        @DisplayName("B3.1 invalid: driver over 50 + capacity over 50 rejected")
        void over50AndLargeCapacityRejected() {
            LocalDate birth = LocalDate.now().minusYears(55);
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> BusValidator.validateDriverAgeCapacity(birth, 60));
            assertTrue(ex.getMessage().startsWith("B3"));
        }

        @Test
        @DisplayName("B3.2 normal: driver over 50 + capacity 50 or less allowed")
        void over50AndSmallCapacityAllowed() {
            LocalDate birth = LocalDate.now().minusYears(55);
            assertDoesNotThrow(() -> BusValidator.validateDriverAgeCapacity(birth, 45));
        }

        @Test
        @DisplayName("B3.3 normal: driver under 50 + capacity over 50 allowed")
        void under50AndLargeCapacityAllowed() {
            LocalDate birth = LocalDate.now().minusYears(40);
            assertDoesNotThrow(() -> BusValidator.validateDriverAgeCapacity(birth, 60));
        }

        @Test
        @DisplayName("B3.4 edge: driver exactly 50 + capacity over 50 allowed")
        void exactly50Allowed() {
            LocalDate birth = LocalDate.now().minusYears(50);
            assertDoesNotThrow(() -> BusValidator.validateDriverAgeCapacity(birth, 60));
        }
    }

    @Nested
    @DisplayName("B4: Experience required for electric buses")
    class B4 {
        @Test
        @DisplayName("B4.1 invalid: low experience + electric rejected")
        void lowExperienceElectricRejected() {
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> BusValidator.validateDriverExperienceForElectric(3, "Electric"));
            assertTrue(ex.getMessage().startsWith("B4"));
        }

        @Test
        @DisplayName("B4.2 normal: high experience + electric allowed")
        void highExperienceElectricAllowed() {
            assertDoesNotThrow(() -> BusValidator.validateDriverExperienceForElectric(6, "Electric"));
        }

        @Test
        @DisplayName("B4.3 normal: low experience + non-electric allowed")
        void lowExperienceDieselAllowed() {
            assertDoesNotThrow(() -> BusValidator.validateDriverExperienceForElectric(3, "Diesel"));
        }

        @Test
        @DisplayName("B4.4 edge: exactly 5 years + electric rejected (code requires more than 5)")
        void exactly5ExperienceElectricRejected() {
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> BusValidator.validateDriverExperienceForElectric(5, "Electric"));
            assertTrue(ex.getMessage().startsWith("B4"));
        }
    }

    @Nested
    @DisplayName("B5: Licence required for hybrid/electric buses")
    class B5 {
        @Test
        @DisplayName("B5.1 invalid: Medium licence + hybrid rejected")
        void mediumLicenceHybridRejected() {
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> BusValidator.validateDriverLicenseForFuelType("Medium", "Hybrid"));
            assertTrue(ex.getMessage().startsWith("B5"));
        }

        @Test
        @DisplayName("B5.2 normal: Medium licence + diesel allowed")
        void mediumLicenceDieselAllowed() {
            assertDoesNotThrow(() -> BusValidator.validateDriverLicenseForFuelType("Medium", "Diesel"));
        }

        @Test
        @DisplayName("B5.3 normal: PublicTransport licence + hybrid allowed")
        void publicTransportLicenceHybridAllowed() {
            assertDoesNotThrow(() -> BusValidator.validateDriverLicenseForFuelType("PublicTransport", "Hybrid"));
        }

        @Test
        @DisplayName("B5.4 normal: Heavy licence + electric allowed")
        void heavyLicenceElectricAllowed() {
            assertDoesNotThrow(() -> BusValidator.validateDriverLicenseForFuelType("Heavy", "Electric"));
        }
    }
}