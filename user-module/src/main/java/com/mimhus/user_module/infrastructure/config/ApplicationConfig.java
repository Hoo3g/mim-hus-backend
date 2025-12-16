package com.mimhus.user_module.infrastructure.config;

import com.mimhus.user_module.domain.repository.CompanyRepository;
import com.mimhus.user_module.domain.service.CompanyService;
import com.mimhus.user_module.domain.service.impl.CompanyServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {
    
    @Bean
    public CompanyService companyService(CompanyRepository companyRepository) {
        return new CompanyServiceImpl(companyRepository);
    }
}