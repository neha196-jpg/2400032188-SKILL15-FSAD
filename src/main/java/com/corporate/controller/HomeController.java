package com.corporate.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HomeController {

    @GetMapping({"/", "/index"})
    public Map<String, Object> home() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "JWT Auth Portal is running");
        response.put("publicEndpoints", new String[]{"POST /api/login", "POST /api/register", "POST /api/auth/login"});
        response.put("status", "OK");
        return response;
    }
}
