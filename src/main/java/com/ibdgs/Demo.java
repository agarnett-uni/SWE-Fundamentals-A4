
package com.ibdgs;

import com.ibdgs.model.Driver;
import com.ibdgs.repository.DriverRepository;

import java.nio.file.Path;

public class Demo {
    public static void main(String[] args) {
        Path file = Path.of("data", "drivers.txt");
        DriverRepository repo = new DriverRepository(file);

        System.out.println("Drivers before: " + repo.count());

        Driver d = new Driver(
                "23#@$%XYAB",
                "John Smith",
                5,
                "Heavy",
                "123|Main Street|Melbourne|VIC|Australia",
                "15-06-1980");

        repo.add(d);

        System.out.println("Drivers after:  " + repo.count());
        System.out.println("Written to: " + file.toAbsolutePath());
    }
}