package com.uday.secondbrain.controller;

import com.uday.secondbrain.dto.HealthResponse;
import com.uday.secondbrain.service.HealthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController // annotation for the class that handles the request.
public class HomeController {

    private final HealthService healthService; //-> here di is injected and spring gives you an object.
    public HomeController(HealthService healthService) {
        this.healthService = healthService;
    }

    // Rest Request
    @GetMapping("/")
        public HealthResponse home() {
        return healthService.getHealth();

//        return HealthService.getHealth(); it is a wrong method because a non-static method is being called.
        }
    }


