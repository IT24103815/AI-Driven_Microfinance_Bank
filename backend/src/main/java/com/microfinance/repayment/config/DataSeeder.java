package com.microfinance.repayment.config;

import com.microfinance.repayment.model.Loan;
import com.microfinance.repayment.model.enums.LoanStatus;
import com.microfinance.repayment.repository.LoanRepository;
import com.microfinance.repayment.service.RepaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private RepaymentService repaymentService;

    @Autowired
    private com.microfinance.repayment.repository.RepaymentRepository repaymentRepository;

    @Override
    public void run(String... args) throws Exception {
        loanRepository.deleteAll();
        repaymentRepository.deleteAll();

        Loan loan1 = new Loan();
        loan1.setLoanId("L-1001");
        loan1.setApplicantId("APP-001");
        loan1.setPrincipalAmount(new BigDecimal("5000"));
        loan1.setAnnualInterestRate(12.0);
        loan1.setRepaymentPeriodMonths(12);
        loan1.setRiskLabel("LOW");
        loan1.setLoanStatus(LoanStatus.ACTIVE);
        loan1.setBranch("West");

        Loan loan2 = new Loan();
        loan2.setLoanId("L-1002");
        loan2.setApplicantId("APP-002");
        loan2.setPrincipalAmount(new BigDecimal("10000"));
        loan2.setAnnualInterestRate(15.0);
        loan2.setRepaymentPeriodMonths(24);
        loan2.setRiskLabel("MEDIUM");
        loan2.setLoanStatus(LoanStatus.ACTIVE);
        loan2.setBranch("East");

        Loan loan3 = new Loan();
        loan3.setLoanId("L-1003");
        loan3.setApplicantId("APP-003");
        loan3.setPrincipalAmount(new BigDecimal("3000"));
        loan3.setAnnualInterestRate(10.0);
        loan3.setRepaymentPeriodMonths(6);
        loan3.setRiskLabel("HIGH");
        loan3.setLoanStatus(LoanStatus.ACTIVE);
        loan3.setBranch("North");

        loanRepository.saveAll(List.of(loan1, loan2, loan3));

        repaymentService.generateSchedule("L-1001");
        repaymentService.generateSchedule("L-1002");
        
        List<com.microfinance.repayment.model.Repayment> schedule3 = repaymentService.generateSchedule("L-1003");
        // Make the first installment deliberately overdue (e.g., due 5 days ago)
        if (!schedule3.isEmpty()) {
            com.microfinance.repayment.model.Repayment first = schedule3.get(0);
            first.setDueDate(java.time.LocalDate.now().minusDays(5));
            repaymentRepository.save(first);
        }

        System.out.println("Dummy data seeded to MongoDB! L-1003 has an overdue installment for testing.");
    }
}
