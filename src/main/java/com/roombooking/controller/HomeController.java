
package com.roombooking.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
                "application", "Room Booking Management System",
                "status", "Running",
                "message", "Backend is successfully deployed!"
        );
    }
}
