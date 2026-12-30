package com.shopeinfach.order.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record OrderAddressRequest(

        @NotBlank(message = "First name is required")
        @Size(max = 100)
        String firstName,

        @NotBlank(message = "last name is required")
        @Size(max = 100)
        String lastName,

        @Size(max = 100)
        String phone,

        @NotBlank(message = "street is required")
        @Size(max = 255)
        String street,

        @NotBlank(message = "house number is required")
        @Size(max = 30)
        String houseNumber,

        @Size(max = 255)
        String addressLine2,

        @NotBlank(message = "postal code is required")
        @Size(max = 30)
        String postalCode,

        @NotBlank(message = "city is required")
        @Size(max = 100)
        String city,

        @NotBlank(message = "city is required")
        @Pattern(
                regexp = "[A-Z]{2}",
                message = "country code must contain two upper case letter"
        )
        String country
) {
}
