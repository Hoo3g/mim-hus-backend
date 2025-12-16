package com.mimhus.order_module.domain.valueobjects;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Address {
    private final String street;
    private final String district;
    private final String city;
    private final String fullAddress;
    
    public Address(String street, String district, String city, String fullAddress) {
        if (fullAddress == null || fullAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("Address cannot be empty");
        }
        this.fullAddress = fullAddress.trim();
        this.street = street;
        this.district = district;
        this.city = city;
    }
}
