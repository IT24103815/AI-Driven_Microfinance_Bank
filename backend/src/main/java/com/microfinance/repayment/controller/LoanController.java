package com.microfinance.repayment.controller;

import com.microfinance.repayment.model.Loan;
import com.microfinance.repayment.repository.LoanRepository;
import com.microfinance.repayment.service.RepaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/loans")
public class LoanController {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private RepaymentService repaymentService;

    @GetMapping
    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    @PostMapping
    public Loan createLoan(@RequestBody Loan loan) {
        return loanRepository.save(loan);
    }

    @PostMapping("/close-early/{loanId}")
    public String closeEarly(@PathVariable String loanId) {
        return repaymentService.settleEarly(loanId);
    }

    @PutMapping("/{id}")
    public Loan updateLoan(@PathVariable String id, @RequestBody Loan loanDetails) {
        return loanRepository.findById(id).map(loan -> {
            if (loanDetails.getLoanId() != null) loan.setLoanId(loanDetails.getLoanId());
            if (loanDetails.getApplicantId() != null) loan.setApplicantId(loanDetails.getApplicantId());
            if (loanDetails.getPrincipalAmount() != null) loan.setPrincipalAmount(loanDetails.getPrincipalAmount());
            if (loanDetails.getAnnualInterestRate() != 0) loan.setAnnualInterestRate(loanDetails.getAnnualInterestRate());
            if (loanDetails.getRepaymentPeriodMonths() != 0) loan.setRepaymentPeriodMonths(loanDetails.getRepaymentPeriodMonths());
            if (loanDetails.getRiskLabel() != null) loan.setRiskLabel(loanDetails.getRiskLabel());
            if (loanDetails.getLoanStatus() != null) loan.setLoanStatus(loanDetails.getLoanStatus());
            if (loanDetails.getBranch() != null) loan.setBranch(loanDetails.getBranch());
            return loanRepository.save(loan);
        }).orElseThrow(() -> new RuntimeException("Loan not found with id " + id));
    }

    @DeleteMapping("/{id}")
    public void deleteLoan(@PathVariable String id) {
        loanRepository.deleteById(id);
    }
}
