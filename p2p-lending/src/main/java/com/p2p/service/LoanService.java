package com.p2p.service;

import com.p2p.domain.Borrower;
import com.p2p.domain.Loan;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.math.BigDecimal;

/**
 * Service untuk membuat loan — TC-01 s/d TC-04.
 *
 * Hasil Refactor (Fowler):
 *  - Extract Method  : validateBorrower(), validateAmount()
 *  - Move Method     : canApplyLoan() ke Borrower, applyScore() ke Loan
 *  - Replace Magic # : CREDIT_SCORE_THRESHOLD = 600
 */
public class LoanService {

    private static final Logger log = LogManager.getLogger(LoanService.class);

    // Refactor TC-03: Replace Magic Number (Fowler)
    private static final int CREDIT_SCORE_THRESHOLD = 600;

    public Loan createLoan(Borrower borrower, BigDecimal amount) {
        log.info("createLoan: verified={}, score={}, amount={}",
                 borrower.isVerified(), borrower.getCreditScore(), amount);

        validateBorrower(borrower);  // TC-01
        validateAmount(amount);      // TC-02

        Loan loan = new Loan();
        loan.applyScore(borrower.getCreditScore(), CREDIT_SCORE_THRESHOLD); // TC-03 & TC-04

        log.info("Loan berhasil dibuat dengan status: {}", loan.getStatus());
        return loan;
    }

    // Extract Method (Fowler) — TC-01
    private void validateBorrower(Borrower borrower) {
        if (!borrower.canApplyLoan()) {
            log.warn("Borrower tidak terverifikasi — loan ditolak");
            throw new IllegalArgumentException("Borrower not verified");
        }
    }

    // Extract Method (Fowler) — TC-02
    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Amount tidak valid: {}", amount);
            throw new IllegalArgumentException("Loan amount must be greater than 0");
        }
    }
}
