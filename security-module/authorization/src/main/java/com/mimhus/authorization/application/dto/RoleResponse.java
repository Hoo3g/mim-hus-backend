package com.mimhus.authorization.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RoleResponse {
    private String id;
    private String code;
    private String name;
    private String meta;
}