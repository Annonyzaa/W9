package com.p2p;

import com.p2p.domain.Borrower;
import com.p2p.domain.Loan;
import com.p2p.service.LoanService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.util.Scanner;

/**
 * Aplikasi simulasi P2P Lending — Loan Creation (TC-01 s/d TC-04).
 */
public class App {

    private static final Logger log = LogManager.getLogger(App.class);
    static LoanService loanService = new LoanService();
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        log.info("Aplikasi P2P Lending dimulai");
        printBanner();

        boolean running = true;
        while (running) {
            printMenu();
            String pilihan = scanner.nextLine().trim();
            log.debug("Menu dipilih: {}", pilihan);

            switch (pilihan) {
                case "1" -> ajukanPinjaman();
                case "2" -> demonstrasiSemuaKasus();
                case "0" -> {
                    log.info("Aplikasi ditutup");
                    System.out.println("\n👋 Sampai jumpa!\n");
                    running = false;
                }
                default -> System.out.println("⚠️  Pilihan tidak valid.\n");
            }
        }
    }

    // ════════════════════════════════════════════════
    // MENU
    // ════════════════════════════════════════════════

    static void printBanner() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║       💰 SIMULASI P2P LENDING APP        ║");
        System.out.println("║    Loan Creation — TC-01 s/d TC-04       ║");
        System.out.println("╚══════════════════════════════════════════╝\n");
    }

    static void printMenu() {
        System.out.println("┌─────────────────────────────────────────┐");
        System.out.println("│  MENU UTAMA                             │");
        System.out.println("│  1. Ajukan Pinjaman (Input Manual)      │");
        System.out.println("│  2. Demo Semua Kasus (TC-01 s/d TC-04)  │");
        System.out.println("│  0. Keluar                              │");
        System.out.println("└─────────────────────────────────────────┘");
        System.out.print("Pilih menu: ");
    }

    // ════════════════════════════════════════════════
    // MENU 1 — Input Manual
    // ════════════════════════════════════════════════

    static void ajukanPinjaman() {
        System.out.println("\n══════════════════════════════════════════");
        System.out.println("  📋 PENGAJUAN PINJAMAN");
        System.out.println("══════════════════════════════════════════");

        System.out.print("Nama Borrower       : ");
        String nama = scanner.nextLine();

        System.out.print("Sudah KYC? (y/n)    : ");
        boolean kyc = scanner.nextLine().trim().equalsIgnoreCase("y");

        System.out.print("Credit Score (0-850): ");
        int score;
        try {
            score = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("❌ Credit score tidak valid!\n");
            return;
        }

        System.out.print("Jumlah Pinjaman (Rp): ");
        BigDecimal amount;
        try {
            amount = new BigDecimal(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("❌ Jumlah tidak valid!\n");
            return;
        }

        log.info("Pengajuan: nama={}, kyc={}, score={}, amount={}", nama, kyc, score, amount);
        Borrower borrower = new Borrower(kyc, score);

        System.out.println("\n⏳ Memproses pengajuan...");
        System.out.println("─────────────────────────────────────────");

        try {
            Loan loan = loanService.createLoan(borrower, amount);
            System.out.printf("  Borrower     : %s%n", nama);
            System.out.printf("  KYC          : %s%n", kyc ? "✅ Terverifikasi" : "❌ Belum");
            System.out.printf("  Credit Score : %d%n", score);
            System.out.printf("  Jumlah       : Rp %,.0f%n", amount.doubleValue());
            System.out.printf("  Status Loan  : %s%n", statusLabel(loan.getStatus()));
        } catch (IllegalArgumentException e) {
            log.warn("Pengajuan ditolak: {}", e.getMessage());
            System.out.printf("  ❌ DITOLAK: %s%n", e.getMessage());
        }

        System.out.println("─────────────────────────────────────────\n");
    }

    // ════════════════════════════════════════════════
    // MENU 2 — Demo Semua Kasus
    // ════════════════════════════════════════════════

    static void demonstrasiSemuaKasus() {
        System.out.println("\n══════════════════════════════════════════");
        System.out.println("  🧪 DEMO TC-01 s/d TC-04");
        System.out.println("══════════════════════════════════════════\n");

        // TC-01: Borrower tidak verified
        demoKasus("TC-01", "Borrower belum KYC",
            new Borrower(false, 700), BigDecimal.valueOf(1000));

        // TC-02: Amount = 0
        demoKasus("TC-02a", "Amount = 0",
            new Borrower(true, 700), BigDecimal.ZERO);

        // TC-02: Amount negatif
        demoKasus("TC-02b", "Amount negatif (-500)",
            new Borrower(true, 700), BigDecimal.valueOf(-500));

        // TC-03: Credit score tinggi → APPROVED
        demoKasus("TC-03", "Credit score 700 (>= 600) → APPROVED",
            new Borrower(true, 700), BigDecimal.valueOf(1000));

        // TC-04: Credit score rendah → REJECTED
        demoKasus("TC-04", "Credit score 500 (< 600) → REJECTED",
            new Borrower(true, 500), BigDecimal.valueOf(1000));

        System.out.println("══════════════════════════════════════════\n");
    }

    static void demoKasus(String tc, String deskripsi, Borrower borrower, BigDecimal amount) {
        System.out.printf("┌─ %s: %s%n", tc, deskripsi);
        System.out.printf("│  KYC=%s | Score=%d | Amount=Rp %,.0f%n",
            borrower.isVerified() ? "✅" : "❌", borrower.getCreditScore(),
            amount.doubleValue());
        try {
            Loan loan = loanService.createLoan(borrower, amount);
            System.out.printf("│  Hasil  : %s%n", statusLabel(loan.getStatus()));
        } catch (IllegalArgumentException e) {
            System.out.printf("│  Hasil  : ❌ Exception — %s%n", e.getMessage());
        }
        System.out.println("└──────────────────────────────────────\n");
    }

    // ════════════════════════════════════════════════
    // HELPER
    // ════════════════════════════════════════════════

    static String statusLabel(Loan.Status status) {
        return switch (status) {
            case PENDING  -> "⏳ PENDING";
            case APPROVED -> "✅ APPROVED";
            case REJECTED -> "❌ REJECTED";
        };
    }
}
