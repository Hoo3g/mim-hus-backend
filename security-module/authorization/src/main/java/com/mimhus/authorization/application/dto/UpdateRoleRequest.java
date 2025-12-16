package com.mimhus.authorization.application.dto;

import lombok.Data;
import lombok.Getter;

@Data
@Getter
public class UpdateRoleRequest {
    private String code;
    private String name;
    private String meta;
}