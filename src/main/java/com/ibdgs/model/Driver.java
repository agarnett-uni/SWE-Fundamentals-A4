package com.ibdgs.model;

import java.util.Objects;

public class Driver {
    private String driverID;
    private String name;
    private int experienceYears;
    private String licenseType; 
    private String address;
    private String birthdate;   

    public Driver() { }

    public Driver(String driverID, String name, int experienceYears,
                  String licenseType, String address, String birthdate) {
        this.driverID = driverID;
        this.name = name;
        this.experienceYears = experienceYears;
        this.licenseType = licenseType;
        this.address = address;
        this.birthdate = birthdate;
    }

    public String getDriverID() { return driverID; }
    public void setDriverID(String driverID) { this.driverID = driverID; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getExperienceYears() { return experienceYears; }
    public void setExperienceYears(int experienceYears) { this.experienceYears = experienceYears; }

    public String getLicenseType() { return licenseType; }
    public void setLicenseType(String licenseType) { this.licenseType = licenseType; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getBirthdate() { return birthdate; }
    public void setBirthdate(String birthdate) { this.birthdate = birthdate; }

    /** Returns a defensive copy of this Driver */
    public Driver copy() {
        return new Driver(driverID, name, experienceYears, licenseType, address, birthdate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Driver d)) return false;
        return experienceYears == d.experienceYears
                && Objects.equals(driverID, d.driverID)
                && Objects.equals(name, d.name)
                && Objects.equals(licenseType, d.licenseType)
                && Objects.equals(address, d.address)
                && Objects.equals(birthdate, d.birthdate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(driverID, name, experienceYears, licenseType, address, birthdate);
    }

    @Override
    public String toString() {
        return "Driver{" + driverID + ", " + name + ", " + experienceYears + "y, "
                + licenseType + ", " + address + ", " + birthdate + "}";
    }
}
