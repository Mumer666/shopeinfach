package com.shopeinfach;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ShopeinfachApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopeinfachApplication.class, args);
    }

}
