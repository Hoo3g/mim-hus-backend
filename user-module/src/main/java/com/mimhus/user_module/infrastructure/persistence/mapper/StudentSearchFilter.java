package com.mimhus.user_module.infrastructure.persistence.mapper;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
public class StudentSearchFilter {
    
    // Subject and Grade filters
    private List<UUID> subjectIds;
    private List<UUID> gradeIds;
    
    // Location filters
    private String city;
    private String district;
    
    // Price filters
    private BigDecimal minRate;
    private BigDecimal maxRate;
    
    // Rating filter
    private BigDecimal minRating;
    
    // Experience filter
    private Integer minExperience;
    
    // Status filters
    private Boolean isFeatured;
    private Boolean isAvailable;
    private Boolean isVerified;
    private Boolean isActive;
    
    // Sorting and pagination (optional)
    private String sortBy; // e.g., "rating", "hourlyRateMin", "createdAt"
    private String sortOrder; // "ASC" or "DESC"
    private Integer page;
    private Integer size;
    
    /**
     * Check if any filter is applied
     */
    public boolean hasFilters() {
        return (subjectIds != null && !subjectIds.isEmpty()) ||
               (gradeIds != null && !gradeIds.isEmpty()) ||
               city != null ||
               district != null ||
               minRate != null ||
               maxRate != null ||
               minRating != null ||
               minExperience != null ||
               isFeatured != null ||
               isAvailable != null ||
               isVerified != null ||
               isActive != null;
    }
    
    /**
     * Check if location filter is applied
     */
    public boolean hasLocationFilter() {
        return city != null || district != null;
    }
    
    /**
     * Check if price filter is applied
     */
    public boolean hasPriceFilter() {
        return minRate != null || maxRate != null;
    }
    
    /**
     * Check if subject filter is applied
     */
    public boolean hasSubjectFilter() {
        return subjectIds != null && !subjectIds.isEmpty();
    }
    
    /**
     * Check if grade filter is applied
     */
    public boolean hasGradeFilter() {
        return gradeIds != null && !gradeIds.isEmpty();
    }
    
    /**
     * Validate price range
     */
    public boolean isValidPriceRange() {
        if (minRate == null || maxRate == null) {
            return true;
        }
        return minRate.compareTo(maxRate) <= 0;
    }
    
    /**
     * Create a default filter (no filters applied)
     */
    public static StudentSearchFilter defaultFilter() {
        return StudentSearchFilter.builder().build();
    }
    
    /**
     * Create filter for featured students only
     */
    public static StudentSearchFilter featuredOnly() {
        return StudentSearchFilter.builder()
                .isFeatured(true)
                .isActive(true)
                .isAvailable(true)
                .build();
    }
    
    /**
     * Create filter for available students only
     */
    public static StudentSearchFilter availableOnly() {
        return StudentSearchFilter.builder()
                .isAvailable(true)
                .isActive(true)
                .build();
    }
}