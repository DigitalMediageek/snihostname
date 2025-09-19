package com.example.snihostname.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class MyController {

    @GetMapping("/foo")
    public String foo() {
        log.info("called foo");
        return "bar";
    }
}
