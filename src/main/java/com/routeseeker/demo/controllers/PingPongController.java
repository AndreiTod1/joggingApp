package com.routeseeker.demo.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingPongController {

    @GetMapping("/api/ping")
    public String ping() {
        return "pong";
    }
}
