package com.microfinance.repayment.repository;

import com.microfinance.repayment.model.Loan;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface LoanRepository extends MongoRepository<Loan, String> {
    Optional<Loan> findByLoanId(String loanId);
}
