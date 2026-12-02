package com.janne6565.wichtler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class WichtlerApplication {

    public static void main(String[] args) {
        SpringApplication.run(WichtlerApplication.class, args);
    }
}
