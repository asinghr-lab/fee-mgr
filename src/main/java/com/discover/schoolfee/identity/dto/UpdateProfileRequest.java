package com.discover.schoolfee.identity.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(

        @Size(max = 100)
        String firstName,

        @Size(max = 100)
        String lastName,

        @Size(max = 100)
        String fatherName,

        @Size(max = 100)
        String motherName,

        @Size(max = 20)
        String mobileNumber,

        @Size(max = 255)
        String addressLine1,

        @Size(max = 255)
        String addressLine2,

        @Size(max = 100)
        String city,

        @Size(max = 100)
        String state
) {
}