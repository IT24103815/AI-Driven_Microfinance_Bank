package com.microfinance.repayment.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Document(collection = "payments")
public class Payment {
    @Id
    private String id;
    private String paymentId;
    private String loanId;
    private int installmentNumber;
    private BigDecimal amountPaid;
    private LocalDate paymentDate;
    private BigDecimal lateFeePaid;
    private String recordedBy;
}
