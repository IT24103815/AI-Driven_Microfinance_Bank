package com.microfinance.repayment;

import com.microfinance.repayment.model.Repayment;
import com.microfinance.repayment.model.enums.RepaymentStatus;
import com.microfinance.repayment.repository.RepaymentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@SpringBootApplication
public class RepaymentApplication {

    public static void main(String[] args) {
        SpringApplication.run(RepaymentApplication.class, args);
    }

    @Bean
    CommandLineRunner runner(RepaymentRepository repository) {
        return args -> {
            // Check if data already exists so we don't duplicate it every restart
            if (repository.count() == 0) {
                System.out.println("Seeding dummy data to MongoDB...");

                // 1. Create an OVERDUE installment (5 days ago)
                Repayment overdue = new Repayment();
                overdue.setLoanId("L-1003");
                overdue.setInstallmentNumber(1);
                overdue.setEmi(new BigDecimal("5000.0"));
                overdue.setDueDate(LocalDate.now().minusDays(5)); // PAST DATE
                overdue.setStatus(RepaymentStatus.PENDING);

                // 2. Create a PAID installment
                Repayment paid = new Repayment();
                paid.setLoanId("L-1003");
                paid.setInstallmentNumber(2);
                paid.setEmi(new BigDecimal("5000.0"));
                paid.setDueDate(LocalDate.now().plusDays(25)); // FUTURE DATE
                paid.setStatus(RepaymentStatus.PAID);

                repository.saveAll(List.of(overdue, paid));
                System.out.println("Dummy data seeded! L-1003 now has one overdue installment.");
            } else {
                System.out.println("Database already contains data. Skipping seeding.");
            }
        };
    }
}