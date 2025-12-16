package com.mimhus.user_module.infrastructure.persistence.repository;

import com.mimhus.user_module.infrastructure.persistence.entity.CompanyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompanyJpaRepository extends JpaRepository<CompanyEntity, UUID> {
    
    Optional<CompanyEntity> findByEmail(String email);
    
    Optional<CompanyEntity> findByPhone(String phone);
    
    List<CompanyEntity> findByCity(String city);
    
    List<CompanyEntity> findByDistrict(String district);
    
    List<CompanyEntity> findByCityAndDistrict(String city, String district);
    
    List<CompanyEntity> findByIsVerifiedTrue();
    
    List<CompanyEntity> findByIsActiveTrue();
    
    List<CompanyEntity> findByLockedTrue();
    
    @Query("SELECT p FROM CompanyEntity p WHERE " +
           "(:city IS NULL OR p.city = :city) AND " +
           "(:district IS NULL OR p.district = :district) AND " +
           "(:isVerified IS NULL OR p.isVerified = :isVerified) AND " +
           "(:isActive IS NULL OR p.isActive = :isActive) AND " +
           "(:isLocked IS NULL OR p.locked = :isLocked)")
    List<CompanyEntity> findByFilters(
            @Param("city") String city,
            @Param("district") String district,
            @Param("isVerified") Boolean isVerified,
            @Param("isActive") Boolean isActive,
            @Param("isLocked") Boolean isLocked
    );
    
    long countByCity(String city);
    
    long countByIsVerifiedTrue();
    
    long countByIsActiveTrue();
}