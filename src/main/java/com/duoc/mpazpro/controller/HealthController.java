package com.duoc.mpazpro.controller;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Map<String, String> health() {

        return Map.of(
            "status", "UP",
            "application", "MpazPro Backend",
            "version", "1.0.0"
        );
    }
}
