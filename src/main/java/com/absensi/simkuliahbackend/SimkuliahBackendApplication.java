package com.absensi.simkuliahbackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SimkuliahBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(SimkuliahBackendApplication.class, args);
    }

}
