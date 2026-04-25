package com.p2p.domain;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Merepresentasikan peminjam (borrower) dalam sistem P2P Lending.
 */
public class Borrower {

    private static final Logger log = LogManager.getLogger(Borrower.class);

    private boolean verified;
    private int creditScore;

    public Borrower(boolean verified, int creditScore) {
        this.verified = verified;
        this.creditScore = creditScore;
        log.debug("Borrower dibuat: verified={}, creditScore={}", verified, creditScore);
    }

    public boolean isVerified() { return verified; }
    public int getCreditScore() { return creditScore; }

    // =========================
    // DOMAIN BEHAVIOR
    // =========================

    /**
     * Refactor Step 2 (Fowler: Move Method)
     * Business rule: borrower harus sudah lolos KYC.
     */
    public boolean canApplyLoan() {
        return verified;
    }
}
