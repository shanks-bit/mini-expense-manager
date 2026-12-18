package com.example.expense.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseView(Long id, LocalDate date, BigDecimal amount, String vendor,
                          String category, String description, boolean anomaly, BigDecimal categoryAverage) {}
