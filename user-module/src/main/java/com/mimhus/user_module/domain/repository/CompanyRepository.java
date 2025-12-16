package com.mimhus.user_module.domain.repository;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.domain.model.Company;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository {

    Company save(Company company);

    Optional<Company> findById(UserId userId);
    Optional<Company> findByEmail(String email);
    Optional<Company> findByPhone(String phone);

    boolean existsById(UserId userId);

    void deleteById(UserId userId);

    List<Company> findAll();
    List<Company> findByCity(String city);
    List<Company> findByDistrict(String district);
    List<Company> findByCityAndDistrict(String city, String district);
    List<Company> findVerifiedCompanys();
    List<Company> findActiveCompanys();
    List<Company> findLockedCompanys();

    /**
     * Tìm Companys theo nhiều tiêu chí (filtering)
     */
    List<Company> findByFilters(
            String city,
            String district,
            Boolean isVerified,
            Boolean isActive,
            Boolean isLocked
    );

    long count();
    long countByCity(String city);
    long countVerified();
    long countActive();
}
