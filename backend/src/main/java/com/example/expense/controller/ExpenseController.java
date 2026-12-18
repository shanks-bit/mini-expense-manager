package com.example.expense.controller;

import com.example.expense.dto.*;
import com.example.expense.service.*;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.YearMonth;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ExpenseController {
    private final ExpenseService service;
    private final CsvImportService csvService;

    public ExpenseController(ExpenseService service, CsvImportService csvService) {
        this.service = service; this.csvService = csvService;
    }

    @GetMapping("/expenses")
    public List<ExpenseView> expenses() { return service.list(); }

    @PostMapping("/expenses")
    public ExpenseView add(@Valid @RequestBody ExpenseRequest request) { return service.add(request); }

    @PostMapping("/expenses/import")
    public Map<String, Object> importCsv(@RequestParam("file") MultipartFile file) throws IOException {
        return csvService.importCsv(file);
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(@RequestParam(required = false) String month) {
        return service.dashboard(month == null ? YearMonth.now() : YearMonth.parse(month));
    }

    @GetMapping("/rules")
    public List<Map<String, String>> rules() { return service.listRules(); }

    @PostMapping("/rules")
    public Map<String, Object> upsertRule(@RequestBody Map<String, String> body) {
        return service.upsertRule(body.get("vendor"), body.get("category"));
    }
}
