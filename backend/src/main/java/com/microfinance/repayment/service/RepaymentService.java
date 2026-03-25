package com.microfinance.repayment.service;

import com.microfinance.repayment.model.Loan;
import com.microfinance.repayment.model.Repayment;
import com.microfinance.repayment.model.enums.LoanStatus;
import com.microfinance.repayment.model.enums.RepaymentStatus;
import com.microfinance.repayment.repository.LoanRepository;
import com.microfinance.repayment.repository.RepaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RepaymentService {

    private final LoanRepository loanRepository;
    private final RepaymentRepository repaymentRepository;

    private static final int GRACE_PERIOD_DAYS = 3;
    private static final BigDecimal LATE_FEE_PERCENTAGE = new BigDecimal("0.02");

    public List<Repayment> generateSchedule(String loanId) {
        Loan loan = loanRepository.findByLoanId(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found"));

        // Check if schedule already exists
        List<Repayment> existing = repaymentRepository.findByLoanIdOrderByInstallmentNumberAsc(loanId);
        if (!existing.isEmpty()) {
            return existing;
        }

        BigDecimal p = loan.getPrincipalAmount();
        double r = (loan.getAnnualInterestRate() / 12) / 100.0;
        int n = loan.getRepaymentPeriodMonths();

        // EMI = [P x R x (1+R)^N]/[(1+R)^N-1]
        BigDecimal emi;
        if (r > 0) {
            double mathEmi = (p.doubleValue() * r * Math.pow(1 + r, n)) / (Math.pow(1 + r, (!Double.isNaN(n) ? n : 0)) - 1); // safe n
            // Since n is an int, Math.pow(1+r, n) is fine.
            mathEmi = (p.doubleValue() * r * Math.pow(1 + r, n)) / (Math.pow(1 + r, n) - 1);
            emi = BigDecimal.valueOf(mathEmi).setScale(2, RoundingMode.HALF_UP);
        } else {
            emi = p.divide(BigDecimal.valueOf(n), 2, RoundingMode.HALF_UP);
        }

        List<Repayment> schedule = new ArrayList<>();
        BigDecimal balance = p;
        LocalDate dueDate = LocalDate.now().plusMonths(1);

        for (int i = 1; i <= n; i++) {
            Repayment rep = new Repayment();
            rep.setLoanId(loanId);
            rep.setInstallmentNumber(i);
            rep.setDueDate(dueDate);
            rep.setOpeningBalance(balance);
            rep.setStatus(RepaymentStatus.PENDING);

            BigDecimal interest = balance.multiply(BigDecimal.valueOf(r)).setScale(2, RoundingMode.HALF_UP);
            BigDecimal principal = emi.subtract(interest);

            if (i == n) {
                // Adjust last installment to prevent rounding issues
                principal = balance;
                emi = principal.add(interest);
            }

            rep.setInterestPortion(interest);
            rep.setPrincipalPortion(principal);
            rep.setEmi(emi);
            balance = balance.subtract(principal).setScale(2, RoundingMode.HALF_UP);
            if (balance.compareTo(BigDecimal.ZERO) < 0)
                balance = BigDecimal.ZERO;

            rep.setClosingBalance(balance);
            schedule.add(rep);
            dueDate = dueDate.plusMonths(1);
        }

        return repaymentRepository.saveAll(schedule);
    }

    public List<Repayment> getSchedule(String loanId) {
        return repaymentRepository.findByLoanIdOrderByInstallmentNumberAsc(loanId);
    }

    public void processOverdues() {
        LocalDate thresholdDate = LocalDate.now().minusDays(GRACE_PERIOD_DAYS);
        List<Repayment> pending = repaymentRepository.findByStatusAndDueDateBefore(RepaymentStatus.PENDING,
                thresholdDate);
        List<Repayment> partial = repaymentRepository.findByStatusAndDueDateBefore(RepaymentStatus.PARTIAL,
                thresholdDate);

        List<Repayment> toUpdate = new ArrayList<>(pending);
        toUpdate.addAll(partial);

        for (Repayment rep : toUpdate) {
            rep.setStatus(RepaymentStatus.OVERDUE);
            BigDecimal remainingEmi = rep.getEmi().subtract(rep.getPaidAmount());
            BigDecimal lateFee = remainingEmi.multiply(LATE_FEE_PERCENTAGE).setScale(2, RoundingMode.HALF_UP);
            rep.setLateFee(lateFee);
        }
        repaymentRepository.saveAll(toUpdate);
    }

    public List<Repayment> getOverdueSummary() {
        return repaymentRepository.findByStatusIn(List.of(RepaymentStatus.OVERDUE));
    }

    public String settleEarly(String loanId) {
        return loanRepository.findByLoanId(loanId).map(loan -> {
            List<Repayment> schedule = repaymentRepository.findByLoanIdOrderByInstallmentNumberAsc(loanId);
            BigDecimal remainingPrincipal = BigDecimal.ZERO;

        for (Repayment rep : schedule) {
            if (rep.getStatus() == RepaymentStatus.PENDING || rep.getStatus() == RepaymentStatus.PARTIAL
                    || rep.getStatus() == RepaymentStatus.OVERDUE) {
                remainingPrincipal = rep.getOpeningBalance(); // At the first unpaid/partially paid installment
                break;
            }
        }

        // Logic here: mark all unpaid as CLOSED, early payment settles the remaining
        // principal.
        for (Repayment rep : schedule) {
            if (rep.getStatus() != RepaymentStatus.PAID) {
                rep.setStatus(RepaymentStatus.CLOSED);
                rep.setPaidAmount(rep.getPaidAmount().add(rep.getPrincipalPortion())); // simplify for early settlement
            }
        }
        repaymentRepository.saveAll(schedule);

            loan.setLoanStatus(LoanStatus.CLOSED);
            loanRepository.save(loan);

            return "Loan " + loanId + " settled successfully! Principle settled: " + remainingPrincipal;
        }).orElse("Loan not found");
    }
}
