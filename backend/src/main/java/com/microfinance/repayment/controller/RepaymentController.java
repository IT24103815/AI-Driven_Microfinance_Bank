package com.microfinance.repayment.controller;

import com.microfinance.repayment.model.Repayment;
import com.microfinance.repayment.service.RepaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/repayments")
public class RepaymentController {

    @Autowired
    private RepaymentService repaymentService;

    @PostMapping("/generate/{loanId}")
    public List<Repayment> generateSchedule(@PathVariable String loanId) {
        return repaymentService.generateSchedule(loanId);
    }

    @GetMapping("/{loanId}")
    public List<Repayment> getSchedule(@PathVariable String loanId) {
        return repaymentService.getSchedule(loanId);
    }

    @GetMapping("/overdue")
    public List<Repayment> getOverdueSummary() {
        return repaymentService.getOverdueSummary();
    }

    @PostMapping("/process-overdues")
    public void processOverdues() {
        repaymentService.processOverdues();
    }
}
