package com.example.expense.model;

import jakarta.persistence.*;

@Entity
@Table(name = "vendor_category_rules", uniqueConstraints = @UniqueConstraint(columnNames = "normalized_vendor"))
public class VendorCategoryRule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "normalized_vendor", nullable = false, unique = true, length = 160)
    private String normalizedVendor;
    @Column(nullable = false, length = 80)
    private String category;

    protected VendorCategoryRule() {}
    public VendorCategoryRule(String normalizedVendor, String category) {
        this.normalizedVendor = normalizedVendor; this.category = category;
    }
    public Long getId() { return id; }
    public String getNormalizedVendor() { return normalizedVendor; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
