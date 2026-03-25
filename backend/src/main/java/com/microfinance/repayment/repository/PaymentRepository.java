package com.microfinance.repayment.repository;

import com.microfinance.repayment.model.Payment;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface PaymentRepository extends MongoRepository<Payment, String> {
    List<Payment> findByLoanIdOrderByPaymentDateDesc(String loanId);
    List<Payment> findByLoanIdAndInstallmentNumber(String loanId, int installmentNumber);
}
