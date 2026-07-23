package com.sample;

import java.util.List;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication // <-- Activates full component scanning and server setup
public class App {
    public static void main(String[] args) {
        // This single line spins up the internal web server and keeps it alive
        SpringApplication.run(App.class, args);
    }
}
