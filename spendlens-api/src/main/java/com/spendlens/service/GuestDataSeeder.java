package com.spendlens.service;

import com.spendlens.domain.*;
import com.spendlens.repository.*;
import com.spendlens.util.EncryptionUtils;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class GuestDataSeeder implements ApplicationListener<ApplicationReadyEvent> {

    public static final String GUEST_EMAIL = "guest@spendlens.app";
    private static final String GUEST_GOOGLE_ID = "guest_demo_user";

    private final UserRepository userRepository;
    private final StatementRepository statementRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final EncryptionUtils encryptionUtils;

    public GuestDataSeeder(UserRepository userRepository,
                           StatementRepository statementRepository,
                           TransactionRepository transactionRepository,
                           CategoryRepository categoryRepository,
                           EncryptionUtils encryptionUtils) {
        this.userRepository = userRepository;
        this.statementRepository = statementRepository;
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.encryptionUtils = encryptionUtils;
    }

    @Override
    @Transactional
    public void onApplicationEvent(ApplicationReadyEvent event) {
        if (userRepository.findByEmail(GUEST_EMAIL).isPresent()) return;

        User guest = new User();
        guest.setGoogleId(GUEST_GOOGLE_ID);
        guest.setEmail(GUEST_EMAIL);
        guest.setDisplayName("Guest User");
        userRepository.save(guest);

        LocalDate today = LocalDate.now();
        Statement stmt = new Statement();
        stmt.setUser(guest);
        stmt.setFilename("demo-statement.pdf");
        stmt.setS3Key("demo/guest-statement.pdf");
        stmt.setBankName("Google Pay");
        stmt.setFileType("PDF");
        stmt.setPeriodStart(today.minusMonths(3).withDayOfMonth(1));
        stmt.setPeriodEnd(today);
        statementRepository.save(stmt);

        Map<String, Category> cats = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(Category::getName, c -> c));

        transactionRepository.saveAll(buildDemoTransactions(guest, stmt, cats, today));
    }

    private List<Transaction> buildDemoTransactions(User guest, Statement stmt,
                                                     Map<String, Category> cats, LocalDate today) {
        List<Transaction> txs = new ArrayList<>();
        LocalDate m0 = today.withDayOfMonth(1);
        LocalDate m1 = m0.minusMonths(1);
        LocalDate m2 = m0.minusMonths(2);

        Category food    = cats.get("Food & Dining");
        Category trans   = cats.get("Transport");
        Category shop    = cats.get("Shopping");
        Category bills   = cats.get("Bills & Utilities");
        Category entmt   = cats.get("Entertainment");
        Category health  = cats.get("Health & Wellness");
        Category salary  = cats.get("Salary & Income");
        Category travel  = cats.get("Travel");

        // ── 2 months ago ──────────────────────────────────────────────────────────
        add(txs, guest, stmt, salary, m2,            "Salary Credit - Infosys Ltd",   "infosys",     75000, "CREDIT");
        add(txs, guest, stmt, food,   m2.plusDays(2),"Swiggy Order",                  "swiggy",       450,  "DEBIT");
        add(txs, guest, stmt, food,   m2.plusDays(4),"Zomato Food Delivery",          "zomato",       680,  "DEBIT");
        add(txs, guest, stmt, trans,  m2.plusDays(5),"Ola Ride",                      "ola",          180,  "DEBIT");
        add(txs, guest, stmt, shop,   m2.plusDays(7),"Amazon India Order",            "amazon",      2499,  "DEBIT");
        add(txs, guest, stmt, bills,  m2.plusDays(8),"Airtel Prepaid Recharge",       "airtel",       299,  "DEBIT");
        add(txs, guest, stmt, entmt,  m2.plusDays(10),"Netflix India Subscription",   "netflix",      649,  "DEBIT");
        add(txs, guest, stmt, health, m2.plusDays(11),"Cult.fit Gym Membership",      "cult.fit",    1200,  "DEBIT");
        add(txs, guest, stmt, shop,   m2.plusDays(13),"Myntra Fashion",               "myntra",      1899,  "DEBIT");
        add(txs, guest, stmt, food,   m2.plusDays(15),"Swiggy Order",                 "swiggy",       350,  "DEBIT");
        add(txs, guest, stmt, travel, m2.plusDays(18),"IRCTC Train Ticket",           "irctc",       1250,  "DEBIT");
        add(txs, guest, stmt, trans,  m2.plusDays(20),"Rapido Bike Ride",             "rapido",        85,  "DEBIT");
        add(txs, guest, stmt, shop,   m2.plusDays(22),"Blinkit Grocery",              "blinkit",     1250,  "DEBIT");

        // ── last month ────────────────────────────────────────────────────────────
        add(txs, guest, stmt, salary, m1,            "Salary Credit - Infosys Ltd",   "infosys",     75000, "CREDIT");
        add(txs, guest, stmt, food,   m1.plusDays(2),"Swiggy Order",                  "swiggy",       520,  "DEBIT");
        add(txs, guest, stmt, food,   m1.plusDays(3),"Zomato Food Delivery",          "zomato",       450,  "DEBIT");
        add(txs, guest, stmt, trans,  m1.plusDays(5),"Uber Ride",                     "uber",         220,  "DEBIT");
        add(txs, guest, stmt, bills,  m1.plusDays(7),"Jio Prepaid Recharge",          "jio",          299,  "DEBIT");
        add(txs, guest, stmt, bills,  m1.plusDays(10),"BESCOM Electricity Bill",      "bescom",      1850,  "DEBIT");
        add(txs, guest, stmt, entmt,  m1.plusDays(12),"Amazon Prime Annual",          "amazon prime",1499,  "DEBIT");
        add(txs, guest, stmt, health, m1.plusDays(14),"Cult.fit Membership",          "cult.fit",     800,  "DEBIT");
        add(txs, guest, stmt, shop,   m1.plusDays(16),"Flipkart Sale",                "flipkart",    3499,  "DEBIT");
        add(txs, guest, stmt, food,   m1.plusDays(18),"Dominos Pizza",                "dominos",      680,  "DEBIT");
        add(txs, guest, stmt, food,   m1.plusDays(20),"Starbucks Coffee",             "starbucks",    320,  "DEBIT");
        add(txs, guest, stmt, trans,  m1.plusDays(22),"Rapido Bike Ride",             "rapido",       120,  "DEBIT");
        add(txs, guest, stmt, shop,   m1.plusDays(25),"Meesho Order",                 "meesho",       799,  "DEBIT");

        // ── current month (only dates up to today) ────────────────────────────────
        addIfPast(txs, guest, stmt, salary, m0,             "Salary Credit - Infosys Ltd", "infosys",    75000, "CREDIT", today);
        addIfPast(txs, guest, stmt, food,   m0.plusDays(2), "Swiggy Order",                "swiggy",      380, "DEBIT",  today);
        addIfPast(txs, guest, stmt, shop,   m0.plusDays(4), "Zepto Grocery",               "zepto",       890, "DEBIT",  today);
        addIfPast(txs, guest, stmt, trans,  m0.plusDays(5), "Ola Ride",                    "ola",         250, "DEBIT",  today);
        addIfPast(txs, guest, stmt, bills,  m0.plusDays(7), "Jio Prepaid Recharge",        "jio",         299, "DEBIT",  today);
        addIfPast(txs, guest, stmt, entmt,  m0.plusDays(9), "Netflix India Subscription",  "netflix",     649, "DEBIT",  today);
        addIfPast(txs, guest, stmt, food,   m0.plusDays(11),"Swiggy Order",                "swiggy",      490, "DEBIT",  today);
        addIfPast(txs, guest, stmt, shop,   m0.plusDays(13),"Amazon India Order",          "amazon",     1999, "DEBIT",  today);
        addIfPast(txs, guest, stmt, food,   m0.plusDays(15),"McDonald's",                  "mcdonalds",   450, "DEBIT",  today);
        addIfPast(txs, guest, stmt, trans,  m0.plusDays(17),"Rapido Bike Ride",            "rapido",       95, "DEBIT",  today);
        addIfPast(txs, guest, stmt, bills,  m0.plusDays(19),"BESCOM Electricity Bill",     "bescom",     2100, "DEBIT",  today);

        return txs;
    }

    private void add(List<Transaction> list, User user, Statement stmt, Category cat,
                     LocalDate date, String desc, String merchant, long amount, String type) {
        Transaction t = new Transaction();
        t.setUser(user);
        t.setStatement(stmt);
        t.setCategory(cat);
        t.setTxDate(date);
        t.setDescriptionEncrypted(encryptionUtils.encrypt(desc));
        t.setMerchantNormalized(merchant);
        t.setAmount(BigDecimal.valueOf(amount));
        t.setTxType(type);
        list.add(t);
    }

    private void addIfPast(List<Transaction> list, User user, Statement stmt, Category cat,
                            LocalDate date, String desc, String merchant, long amount, String type,
                            LocalDate today) {
        if (!date.isAfter(today)) {
            add(list, user, stmt, cat, date, desc, merchant, amount, type);
        }
    }
}
