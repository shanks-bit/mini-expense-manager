package com.example.expense.service;

import com.example.expense.dto.*;
import com.example.expense.model.*;
import com.example.expense.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.*;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExpenseService {
    private final ExpenseRepository expenses;
    private final VendorCategoryRuleRepository rules;

    public ExpenseService(ExpenseRepository expenses, VendorCategoryRuleRepository rules) {
        this.expenses = expenses; this.rules = rules;
    }

    private String normalize(String vendor) {
        return vendor == null ? "" : vendor.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    public String categoryFor(String vendor) {
        String key = normalize(vendor);
        return rules.findByNormalizedVendor(key).map(VendorCategoryRule::getCategory).orElse("Other");
    }

    @Transactional
    public ExpenseView add(ExpenseRequest request) {
        Expense saved = expenses.save(new Expense(request.date(), request.amount(),
            request.vendor().trim(), categoryFor(request.vendor()), request.description()));
        return view(saved);
    }

    @Transactional(readOnly = true)
    public List<ExpenseView> list() {
        return expenses.findAllByOrderByDateDescIdDesc().stream().map(this::view).toList();
    }

    public ExpenseView view(Expense expense) {
        List<Expense> peers = expenses.findByCategory(expense.getCategory()).stream()
            .filter(e -> !Objects.equals(e.getId(), expense.getId())).toList();
        BigDecimal average = peers.isEmpty() ? null :
            peers.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(peers.size()), 2, RoundingMode.HALF_UP);
        boolean anomaly = average != null &&
            expense.getAmount().compareTo(average.multiply(BigDecimal.valueOf(3))) > 0;
        return new ExpenseView(expense.getId(), expense.getDate(), expense.getAmount(), expense.getVendor(),
            expense.getCategory(), expense.getDescription(), anomaly, average);
    }

    @Transactional
    public Map<String, Object> upsertRule(String vendor, String category) {
        String key = normalize(vendor);
        if (key.isBlank() || category == null || category.isBlank()) throw new IllegalArgumentException("Vendor and category are required");
        VendorCategoryRule rule = rules.findByNormalizedVendor(key)
            .orElseGet(() -> new VendorCategoryRule(key, category.trim()));
        rule.setCategory(category.trim());
        rules.save(rule);
        return Map.of("vendor", vendor.trim(), "category", rule.getCategory());
    }

    public List<Map<String, String>> listRules() {
        return rules.findAll().stream().map(r -> Map.of("vendor", r.getNormalizedVendor(), "category", r.getCategory())).toList();
    }

    public Map<String, Object> dashboard(YearMonth month) {
        List<Expense> all = expenses.findAll();
        List<Expense> monthly = all.stream().filter(e -> YearMonth.from(e.getDate()).equals(month)).toList();

        Map<String, BigDecimal> byCategory = monthly.stream().collect(Collectors.groupingBy(
            Expense::getCategory, TreeMap::new,
            Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)));

        Map<String, BigDecimal> byVendor = monthly.stream().collect(Collectors.groupingBy(
            Expense::getVendor, Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)));
        List<Map<String, Object>> topVendors = byVendor.entrySet().stream()
            .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed()).limit(5)
            .map(e -> Map.<String, Object>of("vendor", e.getKey(), "total", e.getValue())).toList();

        List<ExpenseView> anomalies = all.stream().map(this::view).filter(ExpenseView::anomaly).toList();
        return Map.of("month", month.toString(), "monthlyCategoryTotals", byCategory,
            "topVendors", topVendors, "anomalyCount", anomalies.size(), "anomalies", anomalies);
    }
}
