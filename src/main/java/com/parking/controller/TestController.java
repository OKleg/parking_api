package com.parking.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class TestController  {
    @GetMapping("/test")
    public String test() {
        return "Spring Boot is working!";
    }

    @GetMapping("/info/java")
    public Map<String, String> getJavaInfo() {
        Map<String, String> info = new HashMap<>();
        info.put("java.version", System.getProperty("java.version"));
        info.put("java.vendor", System.getProperty("java.vendor"));
        info.put("java.home", System.getProperty("java.home"));
        info.put("java.runtime.version", System.getProperty("java.runtime.version"));
        info.put("java.vm.version", System.getProperty("java.vm.version"));

        return info;
    }
}
