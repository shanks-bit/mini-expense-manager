package com.example.expense.repo;

import com.example.expense.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findAllByOrderByDateDescIdDesc();
    List<Expense> findByCategory(String category);
}
