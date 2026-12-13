package com.roombooking.controller;

import com.roombooking.model.User;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/users")
public class UserController {
    @GetMapping("/me")
    public Map<String, String> myProfile(@AuthenticationPrincipal User user) {
        return Map.of("id", user.getId(), "name", user.getName(),
                "email", user.getEmail(), "role", user.getRole().name());
    }
}
