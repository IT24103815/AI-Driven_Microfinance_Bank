package com.microfinance.repayment.service;

import com.microfinance.repayment.model.Payment;
import com.microfinance.repayment.model.Repayment;
import com.microfinance.repayment.model.enums.RepaymentStatus;
import com.microfinance.repayment.repository.PaymentRepository;
import com.microfinance.repayment.repository.RepaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {
    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private RepaymentRepository repaymentRepository;

    public Payment recordPayment(Payment payment) {
        payment.setPaymentId(UUID.randomUUID().toString());
        payment.setPaymentDate(LocalDate.now());

        Optional<Repayment> repOpt = repaymentRepository.findByLoanIdAndInstallmentNumber(payment.getLoanId(),
                payment.getInstallmentNumber());
        if (repOpt.isPresent()) {
            Repayment rep = repOpt.get();
            BigDecimal totalAmountNeeded = rep.getEmi().add(rep.getLateFee());
            BigDecimal newPaidAmount = rep.getPaidAmount().add(payment.getAmountPaid());

            rep.setPaidAmount(newPaidAmount);
            if (newPaidAmount.compareTo(totalAmountNeeded) >= 0) {
                rep.setStatus(RepaymentStatus.PAID);
            } else if (newPaidAmount.compareTo(BigDecimal.ZERO) > 0) {
                rep.setStatus(RepaymentStatus.PARTIAL);
            }
            repaymentRepository.save(rep);
        }

        return paymentRepository.save(payment);
    }

    public void undoPayment(String loanId, int installmentNumber) {
        List<Payment> payments = paymentRepository.findByLoanIdAndInstallmentNumber(loanId, installmentNumber);
        paymentRepository.deleteAll(payments);

        Optional<Repayment> repOpt = repaymentRepository.findByLoanIdAndInstallmentNumber(loanId, installmentNumber);
        if (repOpt.isPresent()) {
            Repayment rep = repOpt.get();
            rep.setPaidAmount(BigDecimal.ZERO);
            if (rep.getDueDate().isBefore(LocalDate.now().minusDays(3))) {
                rep.setStatus(RepaymentStatus.OVERDUE);
            } else {
                rep.setStatus(RepaymentStatus.PENDING);
            }
            repaymentRepository.save(rep);
        }
    }

    public List<Payment> getHistory(String loanId) {
        return paymentRepository.findByLoanIdOrderByPaymentDateDesc(loanId);
    }
}
