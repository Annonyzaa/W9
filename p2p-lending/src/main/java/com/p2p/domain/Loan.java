package com.p2p.domain;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Domain Loan — hanya untuk kebutuhan TC-01 s/d TC-04 (Loan Creation).
 */
public class Loan {

    private static final Logger log = LogManager.getLogger(Loan.class);

    public enum Status {
        PENDING, APPROVED, REJECTED
    }

    private Status status;

    public Loan() {
        this.status = Status.PENDING;
        log.debug("Loan dibuat dengan status: PENDING");
    }

    public Status getStatus() {
        return status;
    }

    // =========================
    // DOMAIN BEHAVIOR
    // =========================

    /** Refactor Step 3 (Fowler: Replace Hardcoded Status Logic) */
    public void approve() {
        this.status = Status.APPROVED;
        log.debug("Loan di-approve → status=APPROVED");
    }

    public void reject() {
        this.status = Status.REJECTED;
        log.debug("Loan di-reject → status=REJECTED");
    }

    /**
     * Refactor TC-04 (Fowler: Move Method)
     * Credit scoring dipindahkan ke domain agar LoanService hanya orchestration.
     */
    public void applyScore(int creditScore, int threshold) {
        log.debug("applyScore: creditScore={}, threshold={}", creditScore, threshold);
        if (creditScore >= threshold) {
            approve();
        } else {
            reject();
        }
    }
}
