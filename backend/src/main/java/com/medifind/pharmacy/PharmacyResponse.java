package com.medifind.pharmacy;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class PharmacyResponse {

    private Long id;
    private String pharmacyName;
    private String address;
    private String city;
    private String state;
    private String postalCode;
    private Double latitude;
    private Double longitude;
    private String phone;
    private Long ownerId;
    private PharmacyStatus status;
    private LocalDateTime createdAt;
}
