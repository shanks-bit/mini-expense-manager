package com.example.expense.service;

import com.example.expense.model.Expense;
import com.example.expense.repo.ExpenseRepository;
import org.apache.commons.csv.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class CsvImportService {
    private final ExpenseRepository expenses;
    private final ExpenseService expenseService;

    public CsvImportService(ExpenseRepository expenses, ExpenseService expenseService) {
        this.expenses = expenses; this.expenseService = expenseService;
    }

    public Map<String, Object> importCsv(MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new IllegalArgumentException("CSV file is empty");
        int imported = 0;
        List<String> errors = new ArrayList<>();
        try (Reader reader = new InputStreamReader(file.getInputStream());
             CSVParser parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true)
                 .setIgnoreEmptyLines(true).setTrim(true).build().parse(reader)) {
            Map<String, Integer> headers = new HashMap<>();
            parser.getHeaderMap().forEach((k, v) -> headers.put(k.toLowerCase(Locale.ROOT).trim(), v));
            String vendorHeader = headers.containsKey("vendor") ? "vendor" : "vendor_name";
            for (CSVRecord row : parser) {
                try {
                    String date = row.get("date");
                    String amount = row.get("amount");
                    String vendor = row.get(vendorHeader);
                    String description = headers.containsKey("description") ? row.get("description") : "";
                    if (vendor == null || vendor.isBlank()) throw new IllegalArgumentException("vendor is required");
                    expenses.save(new Expense(LocalDate.parse(date), new BigDecimal(amount),
                        vendor.trim(), expenseService.categoryFor(vendor), description));
                    imported++;
                } catch (Exception ex) {
                    errors.add("Row " + row.getRecordNumber() + ": " + ex.getMessage());
                }
            }
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("CSV must contain date, amount, vendor (or vendor_name), and optional description headers");
        }
        return Map.of("imported", imported, "errors", errors);
    }
}
