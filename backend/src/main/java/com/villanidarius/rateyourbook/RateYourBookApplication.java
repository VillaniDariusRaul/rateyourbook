package com.villanidarius.rateyourbook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RateYourBookApplication {

    public static void main(String[] args) {
        SpringApplication.run(RateYourBookApplication.class, args);
    }

}
