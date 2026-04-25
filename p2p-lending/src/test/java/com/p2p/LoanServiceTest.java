package com.p2p;

import com.p2p.domain.Borrower;
import com.p2p.domain.Loan;
import com.p2p.service.LoanService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite P2P Lending — TC-01 s/d TC-04 dengan Log4j.
 */
public class LoanServiceTest {

    private static final Logger log = LogManager.getLogger(LoanServiceTest.class);

    private LoanService loanService;

    @BeforeEach
    void setUp() {
        loanService = new LoanService();
        log.debug("Setup selesai: LoanService di-inisialisasi");
    }

    // ════════════════════════════════════════════════
    // A. LOAN CREATION
    // ════════════════════════════════════════════════

    /**
     * TC-01: Borrower tidak terverifikasi → Exception
     */
    @Test
    void shouldRejectLoanWhenBorrowerNotVerified() {
        log.info("[TC-01] START - shouldRejectLoanWhenBorrowerNotVerified");

        // Arrange
        Borrower borrower = new Borrower(false, 700);
        log.debug("[TC-01] Borrower: verified={}, creditScore={}",
                  borrower.isVerified(), borrower.getCreditScore());
        BigDecimal amount = BigDecimal.valueOf(1000);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            loanService.createLoan(borrower, amount));

        log.info("[TC-01] PASSED - Exception berhasil dilempar untuk borrower tidak terverifikasi");
    }

    /**
     * TC-02: Amount <= 0 → Exception
     */
    @Test
    void shouldRejectLoanWhenAmountIsZeroOrNegative() {
        log.info("[TC-02] START - shouldRejectLoanWhenAmountIsZeroOrNegative");

        // Arrange
        Borrower borrower = new Borrower(true, 700);

        // Kasus: amount = 0
        log.debug("[TC-02] Mencoba amount = 0");
        assertThrows(IllegalArgumentException.class, () ->
            loanService.createLoan(borrower, BigDecimal.ZERO));
        log.debug("[TC-02] Amount=0 berhasil ditolak");

        // Kasus: amount negatif
        log.debug("[TC-02] Mencoba amount = -500");
        assertThrows(IllegalArgumentException.class, () ->
            loanService.createLoan(borrower, BigDecimal.valueOf(-500)));
        log.debug("[TC-02] Amount negatif berhasil ditolak");

        log.info("[TC-02] PASSED - Semua amount tidak valid berhasil ditolak");
    }

    /**
     * TC-03: Credit score >= 600 → Status APPROVED
     */
    @Test
    void shouldApproveLoanWhenCreditScoreHigh() {
        log.info("[TC-03] START - shouldApproveLoanWhenCreditScoreHigh");

        // Arrange
        Borrower borrower = new Borrower(true, 700);
        log.debug("[TC-03] Borrower: verified={}, creditScore={}",
                  borrower.isVerified(), borrower.getCreditScore());

        // Act
        Loan loan = loanService.createLoan(borrower, BigDecimal.valueOf(1000));
        log.debug("[TC-03] Loan dibuat dengan status: {}", loan.getStatus());

        // Assert
        assertEquals(Loan.Status.APPROVED, loan.getStatus());
        log.info("[TC-03] PASSED - Loan status={} sesuai expected (APPROVED)", loan.getStatus());
    }

    /**
     * TC-04: Credit score < 600 → Status REJECTED
     */
    @Test
    void shouldRejectLoanWhenCreditScoreLow() {
        log.info("[TC-04] START - shouldRejectLoanWhenCreditScoreLow");

        // Arrange
        Borrower borrower = new Borrower(true, 500);
        log.debug("[TC-04] Borrower: verified={}, creditScore={}",
                  borrower.isVerified(), borrower.getCreditScore());

        // Act
        Loan loan = loanService.createLoan(borrower, BigDecimal.valueOf(1000));
        log.debug("[TC-04] Loan dibuat dengan status: {}", loan.getStatus());

        // Assert
        assertEquals(Loan.Status.REJECTED, loan.getStatus());
        log.info("[TC-04] PASSED - Loan status={} sesuai expected (REJECTED)", loan.getStatus());
    }
}
