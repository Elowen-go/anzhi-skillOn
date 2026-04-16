package com.skillon.test;

import org.springframework.stereotype.Service;

@Service
public class TestService {
    public String test() {
        return "Test service works!";
    }
}