package com.microfinance.repayment.model;

import com.microfinance.repayment.model.enums.RepaymentStatus;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Document(collection = "repayments")
public class Repayment {
    @Id
    private String id;
    private String loanId;
    private int installmentNumber;
    private LocalDate dueDate;
    private BigDecimal openingBalance;
    private BigDecimal interestPortion;
    private BigDecimal principalPortion;
    private BigDecimal emi;
    private BigDecimal closingBalance;
    private BigDecimal paidAmount = BigDecimal.ZERO;
    private BigDecimal lateFee = BigDecimal.ZERO;
    private RepaymentStatus status;
}
