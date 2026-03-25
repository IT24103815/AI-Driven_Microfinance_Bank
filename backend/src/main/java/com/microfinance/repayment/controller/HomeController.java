package com.microfinance.repayment.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "Microfinance Repayment API is running successfully. Available endpoints: /loans, /payments, /repayments";
    }
}
