package com.mimhus.user_module.domain.service.impl;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.domain.model.Company;
import com.mimhus.user_module.domain.repository.CompanyRepository;
import com.mimhus.user_module.domain.service.CompanyService;
import com.mimhus.user_module.domain.validation.DomainPatterns;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;

    @Override
    public Company createCompany(Company company) {
        validateCompany(company);

        if (companyRepository.existsById(company.getUserId())) {
            throw new IllegalStateException("Company already exists with id: " + company.getUserId().value());
        }

        if (company.getEmail() != null && companyRepository.findByEmail(company.getEmail()).isPresent()) {
            throw new IllegalStateException("Company already exists with email: " + company.getEmail());
        }

        if (company.getPhone() != null && companyRepository.findByPhone(company.getPhone()).isPresent()) {
            throw new IllegalStateException("Company already exists with phone: " + company.getPhone());
        }

        return companyRepository.save(company);
    }

    @Override
    public Company updateCompany(Company company) {
        validateCompany(company);

        if (!companyRepository.existsById(company.getUserId())) {
            throw new IllegalStateException("Company not found with id: " + company.getUserId().value());
        }

        return companyRepository.save(company);
    }

    @Override
    public Optional<Company> getCompanyById(UserId userId) {
        return companyRepository.findById(userId);
    }

    @Override
    public Optional<Company> getCompanyByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        return companyRepository.findByEmail(email);
    }

    @Override
    public Optional<Company> getCompanyByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone cannot be null or empty");
        }
        return companyRepository.findByPhone(phone);
    }

    @Override
    public void deleteCompany(UserId userId) {
        if (!companyRepository.existsById(userId)) {
            throw new IllegalStateException("Company not found with id: " + userId.value());
        }

        if (!canBeDeleted(userId)) {
            throw new IllegalStateException("Company cannot be deleted");
        }

        companyRepository.deleteById(userId);
    }

    @Override
    public boolean existsById(UserId userId) {
        return companyRepository.existsById(userId);
    }

    @Override
    public Company updateAddress(UserId userId, String address, String city, String district) {
        Company company = getCompanyOrThrow(userId);

        Company updatedCompany = rebuildCompany(company)
                .address(address)
                .city(city)
                .district(district)
                .build();

        return companyRepository.save(updatedCompany);
    }

    @Override
    public Company updateCity(UserId userId, String city) {
        Company company = getCompanyOrThrow(userId);

        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City cannot be null or empty");
        }

        Company updatedCompany = rebuildCompany(company)
                .city(city)
                .build();

        return companyRepository.save(updatedCompany);
    }

    @Override
    public Company updateDistrict(UserId userId, String district) {
        Company company = getCompanyOrThrow(userId);

        if (district == null || district.trim().isEmpty()) {
            throw new IllegalArgumentException("District cannot be null or empty");
        }

        Company updatedCompany = rebuildCompany(company)
                .district(district)
                .build();

        return companyRepository.save(updatedCompany);
    }

    @Override
    public Company verifyCompany(UserId userId) {
        Company company = getCompanyOrThrow(userId);

        if (company.isVerified()) {
            throw new IllegalStateException("Company is already verified");
        }

        Company updatedCompany = rebuildCompany(company)
                .isVerified(true)
                .build();

        return companyRepository.save(updatedCompany);
    }

    @Override
    public Company unverifyCompany(UserId userId) {
        Company company = getCompanyOrThrow(userId);

        if (!company.isVerified()) {
            throw new IllegalStateException("Company is already unverified");
        }

        Company updatedCompany = rebuildCompany(company)
                .isVerified(false)
                .build();

        return companyRepository.save(updatedCompany);
    }

    @Override
    public Company activateCompany(UserId userId) {
        Company company = getCompanyOrThrow(userId);

        if (company.isActive()) {
            throw new IllegalStateException("Company is already active");
        }

        if (company.isLocked()) {
            throw new IllegalStateException("Cannot activate a locked company");
        }

        Company updatedCompany = rebuildCompany(company)
                .isActive(true)
                .build();

        return companyRepository.save(updatedCompany);
    }

    @Override
    public Company deactivateCompany(UserId userId) {
        Company company = getCompanyOrThrow(userId);

        if (!company.isActive()) {
            throw new IllegalStateException("Company is already inactive");
        }

        Company updatedCompany = rebuildCompany(company)
                .isActive(false)
                .build();

        return companyRepository.save(updatedCompany);
    }

    @Override
    public Company lockCompany(UserId userId) {
        Company company = getCompanyOrThrow(userId);

        if (company.isLocked()) {
            throw new IllegalStateException("Company is already locked");
        }

        Company updatedCompany = rebuildCompany(company)
                .locked(true)
                .isActive(false)
                .build();

        return companyRepository.save(updatedCompany);
    }

    @Override
    public Company unlockCompany(UserId userId) {
        Company company = getCompanyOrThrow(userId);

        if (!company.isLocked()) {
            throw new IllegalStateException("Company is not locked");
        }

        Company updatedCompany = rebuildCompany(company)
                .locked(false)
                .build();

        return companyRepository.save(updatedCompany);
    }

    @Override
    public Company updateAvatar(UserId userId, String avatarUrl) {
        Company company = getCompanyOrThrow(userId);

        Company updatedCompany = rebuildCompany(company)
                .avatarUrl(avatarUrl)
                .build();

        return companyRepository.save(updatedCompany);
    }

    @Override
    public Company updateFullName(UserId userId, String fullName) {
        Company company = getCompanyOrThrow(userId);

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be null or empty");
        }

        Company updatedCompany = rebuildCompany(company)
                .fullName(fullName)
                .build();

        return companyRepository.save(updatedCompany);
    }

    @Override
    public Company updateEmail(UserId userId, String newEmail) {
        Company company = getCompanyOrThrow(userId);

        if (!isValidEmail(newEmail)) {
            throw new IllegalArgumentException("Invalid email format");
        }

        if (companyRepository.findByEmail(newEmail).isPresent()) {
            throw new IllegalStateException("Email already exists: " + newEmail);
        }

        Company updatedCompany = rebuildCompany(company)
                .email(newEmail)
                .build();

        return companyRepository.save(updatedCompany);
    }

    @Override
    public Company updatePhone(UserId userId, String newPhone) {
        Company company = getCompanyOrThrow(userId);

        if (!isValidPhone(newPhone)) {
            throw new IllegalArgumentException("Invalid phone format");
        }

        if (companyRepository.findByPhone(newPhone).isPresent()) {
            throw new IllegalStateException("Phone already exists: " + newPhone);
        }

        Company updatedCompany = rebuildCompany(company)
                .phone(newPhone)
                .build();

        return companyRepository.save(updatedCompany);
    }

    @Override
    public List<Company> getAllCompanys() {
        return companyRepository.findAll();
    }

    @Override
    public List<Company> getCompanysByCity(String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City cannot be null or empty");
        }
        return companyRepository.findByCity(city);
    }

    @Override
    public List<Company> getCompanysByDistrict(String district) {
        if (district == null || district.trim().isEmpty()) {
            throw new IllegalArgumentException("District cannot be null or empty");
        }
        return companyRepository.findByDistrict(district);
    }

    @Override
    public List<Company> getCompanysByCityAndDistrict(String city, String district) {
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City cannot be null or empty");
        }
        if (district == null || district.trim().isEmpty()) {
            throw new IllegalArgumentException("District cannot be null or empty");
        }
        return companyRepository.findByCityAndDistrict(city, district);
    }

    @Override
    public List<Company> getVerifiedCompanys() {
        return companyRepository.findVerifiedCompanys();
    }

    @Override
    public List<Company> getActiveCompanys() {
        return companyRepository.findActiveCompanys();
    }

    @Override
    public List<Company> getLockedCompanys() {
        return companyRepository.findLockedCompanys();
    }

    @Override
    public List<Company> searchCompanys(
            String city,
            String district,
            Boolean isVerified,
            Boolean isActive,
            Boolean isLocked
    ) {
        return companyRepository.findByFilters(city, district, isVerified, isActive, isLocked);
    }

    @Override
    public void validateCompany(Company company) {
        if (company == null) {
            throw new IllegalArgumentException("Company cannot be null");
        }
        if (company.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be null or empty");
        }
        if (company.getEmail() != null && !isValidEmail(company.getEmail())) {
            throw new IllegalArgumentException("Invalid email format");
        }
        if (company.getPhone() != null && !isValidPhone(company.getPhone())) {
            throw new IllegalArgumentException("Invalid phone format");
        }
    }

    @Override
    public boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return DomainPatterns.EMAIL_PATTERN.matcher(email).matches();
    }

    @Override
    public boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return DomainPatterns.PHONE_PATTERN.matcher(phone).matches();
    }

    @Override
    public boolean canBeDeleted(UserId userId) {
        Company company = getCompanyOrThrow(userId);
        return !company.isLocked();
    }

    @Override
    public long countAllCompanys() {
        return companyRepository.count();
    }

    @Override
    public long countByCity(String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City cannot be null or empty");
        }
        return companyRepository.countByCity(city);
    }

    @Override
    public long countVerifiedCompanys() {
        return companyRepository.countVerified();
    }

    @Override
    public long countActiveCompanys() {
        return companyRepository.countActive();
    }

    // Helper methods

    private Company getCompanyOrThrow(UserId userId) {
        return companyRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Company not found with id: " + userId.value()));
    }

    private Company.CompanyBuilder<?, ?> rebuildCompany(Company company) {
        return Company.builder()
                .userId(company.getUserId())
                .fullName(company.getFullName())
                .email(company.getEmail())
                .phone(company.getPhone())
                .avatarUrl(company.getAvatarUrl())
                .isVerified(company.isVerified())
                .isActive(company.isActive())
                .locked(company.isLocked())
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .address(company.getAddress())
                .city(company.getCity())
                .district(company.getDistrict());
    }
}