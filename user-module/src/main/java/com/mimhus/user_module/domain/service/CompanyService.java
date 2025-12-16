package com.mimhus.user_module.domain.service;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.domain.model.Company;

import java.util.List;
import java.util.Optional;

public interface CompanyService {

    Company createCompany(Company company);
    Company updateCompany(Company company);

    Optional<Company> getCompanyById(UserId userId);
    Optional<Company> getCompanyByEmail(String email);
    Optional<Company> getCompanyByPhone(String phone);

    void deleteCompany(UserId userId);

    boolean existsById(UserId userId);

    Company updateAddress(UserId userId, String address, String city, String district);
    Company updateCity(UserId userId, String city);
    Company updateDistrict(UserId userId, String district);
    Company verifyCompany(UserId userId);
    Company unverifyCompany(UserId userId);
    Company activateCompany(UserId userId);
    Company deactivateCompany(UserId userId);
    Company lockCompany(UserId userId);
    Company unlockCompany(UserId userId);
    Company updateAvatar(UserId userId, String avatarUrl);
    Company updateFullName(UserId userId, String fullName);
    Company updateEmail(UserId userId, String newEmail);
    Company updatePhone(UserId userId, String newPhone);

    List<Company> getAllCompanys();
    List<Company> getCompanysByCity(String city);
    List<Company> getCompanysByDistrict(String district);
    List<Company> getCompanysByCityAndDistrict(String city, String district);
    List<Company> getVerifiedCompanys();
    List<Company> getActiveCompanys();
    List<Company> getLockedCompanys();

    List<Company> searchCompanys(
            String city,
            String district,
            Boolean isVerified,
            Boolean isActive,
            Boolean isLocked
    );

    void validateCompany(Company company);

    boolean isValidEmail(String email);
    boolean isValidPhone(String phone);
    boolean canBeDeleted(UserId userId);

    long countAllCompanys();
    long countByCity(String city);
    long countVerifiedCompanys();
    long countActiveCompanys();
}