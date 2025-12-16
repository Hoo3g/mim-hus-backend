package com.mimhus.user_module.infrastructure.persistence.repository.impl;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.domain.model.Company;
import com.mimhus.user_module.domain.repository.CompanyRepository;
import com.mimhus.user_module.infrastructure.persistence.entity.CompanyEntity;
import com.mimhus.user_module.infrastructure.persistence.mapper.CompanyMapper;
import com.mimhus.user_module.infrastructure.persistence.repository.CompanyJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CompanyRepositoryImpl implements CompanyRepository {
    
    private final CompanyJpaRepository jpaRepository;
    private final CompanyMapper mapper;
    
    @Override
    public Company save(Company company) {
        CompanyEntity entity = mapper.toEntity(company);
        CompanyEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }
    
    @Override
    public Optional<Company> findById(UserId userId) {
        return jpaRepository.findById(UUID.fromString(userId.value()))
                .map(mapper::toDomain);
    }
    
    @Override
    public Optional<Company> findByEmail(String email) {
        return jpaRepository.findByEmail(email)
                .map(mapper::toDomain);
    }
    
    @Override
    public Optional<Company> findByPhone(String phone) {
        return jpaRepository.findByPhone(phone)
                .map(mapper::toDomain);
    }
    
    @Override
    public boolean existsById(UserId userId) {
        return jpaRepository.existsById(UUID.fromString(userId.value()));
    }
    
    @Override
    public void deleteById(UserId userId) {
        jpaRepository.deleteById(UUID.fromString(userId.value()));
    }
    
    @Override
    public List<Company> findAll() {
        return mapper.toDomainList(jpaRepository.findAll());
    }
    
    @Override
    public List<Company> findByCity(String city) {
        return mapper.toDomainList(jpaRepository.findByCity(city));
    }
    
    @Override
    public List<Company> findByDistrict(String district) {
        return mapper.toDomainList(jpaRepository.findByDistrict(district));
    }
    
    @Override
    public List<Company> findByCityAndDistrict(String city, String district) {
        return mapper.toDomainList(jpaRepository.findByCityAndDistrict(city, district));
    }
    
    @Override
    public List<Company> findVerifiedCompanys() {
        return mapper.toDomainList(jpaRepository.findByIsVerifiedTrue());
    }
    
    @Override
    public List<Company> findActiveCompanys() {
        return mapper.toDomainList(jpaRepository.findByIsActiveTrue());
    }
    
    @Override
    public List<Company> findLockedCompanys() {
        return mapper.toDomainList(jpaRepository.findByLockedTrue());
    }
    
    @Override
    public List<Company> findByFilters(
            String city,
            String district,
            Boolean isVerified,
            Boolean isActive,
            Boolean isLocked
    ) {
        return mapper.toDomainList(
                jpaRepository.findByFilters(city, district, isVerified, isActive, isLocked)
        );
    }
    
    @Override
    public long count() {
        return jpaRepository.count();
    }
    
    @Override
    public long countByCity(String city) {
        return jpaRepository.countByCity(city);
    }
    
    @Override
    public long countVerified() {
        return jpaRepository.countByIsVerifiedTrue();
    }
    
    @Override
    public long countActive() {
        return jpaRepository.countByIsActiveTrue();
    }
}