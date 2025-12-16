//package com.mimhus.order_module.application.mapper;
//
//import com.mimhus.order_module.domain.model.ClassPost;
//import org.springframework.stereotype.Component;
//
//import java.util.UUID;
//import java.util.stream.Collectors;
//
//@Component
//public class ClassPostMapper {
//
//    private final ApplicationMapper applicationMapper;
//
//    public ClassPostMapper(ApplicationMapper applicationMapper) {
//        this.applicationMapper = applicationMapper;
//    }
//
//    public ClassPostResponse toResponse(ClassPost classPost) {
//        return ClassPostResponse.builder()
//                .id(classPost.getId())
//                .posterId(UUID.fromString(classPost.getPosterId().value()))
//                .title(classPost.getTitle())
//                .subject(classPost.getSubject())
//                .grade(classPost.getGrade())
//                .requirements(classPost.getRequirements())
//                .minBudget(classPost.getBudgetRange().getMin().getAmount())
//                .maxBudget(classPost.getBudgetRange().getMax().getAmount())
//                .location(ClassPostResponse.AddressResponse.builder()
//                        .city(classPost.getLocation().getCity())
//                        .district(classPost.getLocation().getDistrict())
//                        .street(classPost.getLocation().getStreet())
//                        .build())
//                .status(classPost.getStatus().name())
//                .createdAt(classPost.getCreatedAt())
//                .updatedAt(classPost.getUpdatedAt())
//                .applications(classPost.getApplications().stream()
//                        .map(applicationMapper::toResponse)
//                        .collect(Collectors.toList()))
//                .build();
//    }
//}