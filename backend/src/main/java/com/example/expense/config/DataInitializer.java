package com.example.expense.config;

import com.example.expense.model.VendorCategoryRule;
import com.example.expense.repo.VendorCategoryRuleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedVendorRules(VendorCategoryRuleRepository repository) {
        return args -> {
            seed(repository, "swiggy", "Food");
            seed(repository, "zomato", "Food");
            seed(repository, "uber", "Transport");
            seed(repository, "netflix", "Entertainment");
            seed(repository, "amazon", "Shopping");
        };
    }
    private void seed(VendorCategoryRuleRepository repository, String vendor, String category) {
        if (repository.findByNormalizedVendor(vendor).isEmpty())
            repository.save(new VendorCategoryRule(vendor, category));
    }
}
