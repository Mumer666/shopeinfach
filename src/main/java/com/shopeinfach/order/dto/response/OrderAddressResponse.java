package com.shopeinfach.order.dto.response;

import com.shopeinfach.order.entity.AddressType;

public record OrderAddressResponse(
        Long addressId,
        AddressType addressType,
        String firstName,
        String lastName,
        String phone,
        String street,
        String houseNumber,
        String addressLine2,
        String city,
        String postalCode,
        String countryCode
) {
}
