package com.example.studymate;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "StudyMate is running";
    }

    @GetMapping("/greet")
    public String greet(@RequestParam("name") String name) {
        return "Hello " + name + ", welcome to StudyMate";
    }
}