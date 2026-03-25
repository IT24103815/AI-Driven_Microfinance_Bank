package com.microfinance.repayment.repository;

import com.microfinance.repayment.model.Repayment;
import com.microfinance.repayment.model.enums.RepaymentStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

public interface RepaymentRepository extends MongoRepository<Repayment, String> {
    List<Repayment> findByLoanIdOrderByInstallmentNumberAsc(String loanId);
    Optional<Repayment> findByLoanIdAndInstallmentNumber(String loanId, int installmentNumber);
    List<Repayment> findByStatusAndDueDateBefore(RepaymentStatus status, LocalDate date);
    List<Repayment> findByStatusIn(List<RepaymentStatus> statuses);
}
