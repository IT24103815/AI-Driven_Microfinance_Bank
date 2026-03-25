package com.microfinance.repayment.model;

import com.microfinance.repayment.model.enums.LoanStatus;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;

@Data
@Document(collection = "loans")
public class Loan {
    @Id
    private String id;
    private String loanId;
    private String applicantId;
    private BigDecimal principalAmount;
    private double annualInterestRate;
    private int repaymentPeriodMonths;
    private String riskLabel;
    private LoanStatus loanStatus;
    private String branch;
}
