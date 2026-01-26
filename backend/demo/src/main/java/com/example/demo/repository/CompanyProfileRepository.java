package com.example.demo.repository;

import com.example.demo.entity.CompanyProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface CompanyProfileRepository extends JpaRepository<CompanyProfile, UUID> {
}
