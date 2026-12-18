package com.example.expense.repo;

import com.example.expense.model.VendorCategoryRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface VendorCategoryRuleRepository extends JpaRepository<VendorCategoryRule, Long> {
    Optional<VendorCategoryRule> findByNormalizedVendor(String normalizedVendor);
}
