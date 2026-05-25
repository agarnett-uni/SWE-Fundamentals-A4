package com.ibdgs.unit;

import com.ibdgs.exception.ValidationException;
import com.ibdgs.model.Driver;
import com.ibdgs.validator.DriverValidator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DriverUT {
    private static Driver validDriver() {
        return new Driver(
                "23#@$%XYAB",                                   
                "John Smith",
                5,
                "Heavy",
                "123|Main Street|Melbourne|VIC|Australia",        
                "15-06-1980"                                     
        );
    }


    // D1 - Driver ID format
    @Nested
    @DisplayName("D1: Driver ID format")
    class D1 {

        @Test
        @DisplayName("D1.1 normal: valid 10-char id with digit prefix, specials, uppercase suffix passes")
        void validIdAccepted() {
            // 2,3 digits | #,@,$,%,X,Y (>=2 specials) | A,B uppercase
            assertDoesNotThrow(() -> DriverValidator.validateDriverID("23#@$%XYAB"));
        }

        @Test
        @DisplayName("D1.2 invalid: id shorter than 10 chars rejected")
        void shortIdRejected() {
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> DriverValidator.validateDriverID("23#@$%XYA"));   // 9 chars
            assertTrue(ex.getMessage().startsWith("D1"));
        }

        @Test
        @DisplayName("D1.3 invalid: first character '1' is outside the 2-9 digit range")
        void firstCharOutOfRangeRejected() {
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> DriverValidator.validateDriverID("13#@$%XYAB"));
            assertTrue(ex.getMessage().contains("first two characters"));
        }

        @Test
        @DisplayName("D1.4 invalid: lowercase letters in the last two positions rejected")
        void lowercaseSuffixRejected() {
            assertThrows(ValidationException.class,
                    () -> DriverValidator.validateDriverID("23#@$%XYab"));
        }

        @Test
        @DisplayName("D1.5 edge: only one special character in positions 3-8 rejected")
        void insufficientSpecialsRejected() {
            // positions 3-8 = '#','a','b','c','d','e' -> 1 special, must be >= 2
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> DriverValidator.validateDriverID("23#abcdeAB"));
            assertTrue(ex.getMessage().contains("special characters"));
        }
    }
    // D2 - Address format

    @Nested
    @DisplayName("D2: Address format")
    class D2 {

        @Test
        @DisplayName("D2.1 normal: 5-part pipe-separated address with numeric street # is accepted")
        void validAddressAccepted() {
            assertDoesNotThrow(() ->
                    DriverValidator.validateAddress("123|Main Street|Melbourne|VIC|Australia"));
        }

        @Test
        @DisplayName("D2.2 invalid: comma-separated address rejected (wrong delimiter)")
        void wrongDelimiterRejected() {
            assertThrows(ValidationException.class,
                    () -> DriverValidator.validateAddress("123,Main,Melbourne,VIC,Australia"));
        }

        @Test
        @DisplayName("D2.3 invalid: any empty part is rejected")
        void emptyPartRejected() {
            // City portion is blank
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> DriverValidator.validateAddress("123|Main Street||VIC|Australia"));
            assertTrue(ex.getMessage().contains("part 3"));
        }

        @Test
        @DisplayName("D2.4 edge: street number that is not a positive integer rejected")
        void nonNumericStreetNumberRejected() {
            assertThrows(ValidationException.class,
                    () -> DriverValidator.validateAddress("ABC|Main Street|Melbourne|VIC|Australia"));
        }
    }

    // D3 - Birthdate format
    @Nested
    @DisplayName("D3: Birthdate format DD-MM-YYYY")
    class D3 {

        @Test
        @DisplayName("D3.1 normal: 15-06-1980 is accepted")
        void validBirthdateAccepted() {
            assertDoesNotThrow(() -> DriverValidator.validateBirthdate("15-06-1980"));
        }

        @Test
        @DisplayName("D3.2 invalid: ISO-style 1980-06-15 rejected")
        void wrongFormatRejected() {
            assertThrows(ValidationException.class,
                    () -> DriverValidator.validateBirthdate("1980-06-15"));
        }

        @Test
        @DisplayName("D3.3 invalid: impossible calendar date 31-02-1990 rejected")
        void impossibleDateRejected() {
            assertThrows(ValidationException.class,
                    () -> DriverValidator.validateBirthdate("31-02-1990"));
        }

        @Test
        @DisplayName("D3.4 edge: future birthdate rejected")
        void futureDateRejected() {
            assertThrows(ValidationException.class,
                    () -> DriverValidator.validateBirthdate("01-01-2099"));
        }
    }

    // D4 - License update restriction for experienced drivers    
    @Nested
    @DisplayName("D4: License update restriction (>10 years experience)")
    class D4 {

        @Test
        @DisplayName("D4.1 normal: changing license is allowed when experience is 10 years (not >10)")
        void licenseChangeAllowedAtBoundary() {
            Driver oldD = validDriver();
            oldD.setExperienceYears(10);   
            Driver newD = oldD.copy();
            newD.setLicenseType("PublicTransport");
            assertDoesNotThrow(() -> DriverValidator.validateUpdate(oldD, newD));
        }

        @Test
        @DisplayName("D4.2 invalid: changing license when existing experience is 12 years is rejected")
        void licenseChangeRejectedForExperienced() {
            Driver oldD = validDriver();
            oldD.setExperienceYears(12);
            Driver newD = oldD.copy();
            newD.setLicenseType("PublicTransport");
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> DriverValidator.validateUpdate(oldD, newD));
            assertTrue(ex.getMessage().startsWith("D4"));
        }

        @Test
        @DisplayName("D4.3 edge: experienced driver may update OTHER fields if license is unchanged")
        void otherFieldUpdateAllowedForExperienced() {
            Driver oldD = validDriver();
            oldD.setExperienceYears(15);
            Driver newD = oldD.copy();
            // Same licenseType, just changing address
            newD.setAddress("456|Other Street|Sydney|NSW|Australia");
            assertDoesNotThrow(() -> DriverValidator.validateUpdate(oldD, newD));
        }
    }

    // D5 - Immutable fields on update
    @Nested
    @DisplayName("D5: Immutable fields on update (driverID, name)")
    class D5 {

        @Test
        @DisplayName("D5.1 invalid: changing driverID on update is rejected")
        void driverIdChangeRejected() {
            Driver oldD = validDriver();
            Driver newD = oldD.copy();
            newD.setDriverID("99##$$XXYY");  
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> DriverValidator.validateUpdate(oldD, newD));
            assertTrue(ex.getMessage().contains("driverID"));
        }

        @Test
        @DisplayName("D5.2 invalid: changing name on update is rejected")
        void nameChangeRejected() {
            Driver oldD = validDriver();
            Driver newD = oldD.copy();
            newD.setName("Jane Doe");
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> DriverValidator.validateUpdate(oldD, newD));
            assertTrue(ex.getMessage().contains("name"));
        }

        @Test
        @DisplayName("D5.3 normal: update with unchanged driverID and name succeeds")
        void unchangedImmutablesAllowed() {
            Driver oldD = validDriver();
            Driver newD = oldD.copy();
            newD.setExperienceYears(oldD.getExperienceYears() + 1);
            assertDoesNotThrow(() -> DriverValidator.validateUpdate(oldD, newD));
        }
    }
}
