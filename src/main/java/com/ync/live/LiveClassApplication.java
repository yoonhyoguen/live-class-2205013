package com.ync.live;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class LiveClassApplication {
    public static void main(String[] args) {
        SpringApplication.run(LiveClassApplication.class, args);
    }
}
