package com.microfinance.repayment.controller;

import com.microfinance.repayment.model.Payment;
import com.microfinance.repayment.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/record")
    public Payment recordPayment(@RequestBody Payment payment) {
        return paymentService.recordPayment(payment);
    }

    @GetMapping("/history/{loanId}")
    public List<Payment> getHistory(@PathVariable String loanId) {
        return paymentService.getHistory(loanId);
    }

    @DeleteMapping("/undo/{loanId}/{installmentNumber}")
    public void undoPayment(@PathVariable String loanId, @PathVariable int installmentNumber) {
        paymentService.undoPayment(loanId, installmentNumber);
    }
}
