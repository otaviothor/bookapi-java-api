package com.bookapi.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Starts the BookAPI Spring Boot application. */
@SpringBootApplication
public class BookapiMain {

    /** Launches the application using the supplied command-line arguments. */
    public static void main(String[] args) {
        SpringApplication.run(BookapiMain.class, args);
    }
}