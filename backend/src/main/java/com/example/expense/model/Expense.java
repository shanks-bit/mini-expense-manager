package com.example.expense.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "expenses", indexes = {
    @Index(name = "idx_expense_category", columnList = "category"),
    @Index(name = "idx_expense_date", columnList = "expense_date")
})
public class Expense {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "expense_date", nullable = false)
    private LocalDate date;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, length = 160)
    private String vendor;
    @Column(nullable = false, length = 80)
    private String category;
    @Column(length = 500)
    private String description;

    protected Expense() {}
    public Expense(LocalDate date, BigDecimal amount, String vendor, String category, String description) {
        this.date = date; this.amount = amount; this.vendor = vendor; this.category = category; this.description = description;
    }
    public Long getId() { return id; }
    public LocalDate getDate() { return date; }
    public BigDecimal getAmount() { return amount; }
    public String getVendor() { return vendor; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
}
