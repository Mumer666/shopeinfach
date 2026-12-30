package com.shopeinfach.order.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record CheckoutRequest(
        @NotBlank(message = "email address is required")
        @Email(message = "email should be valid")
        @Size(max = 255)
        String customerEmail,

        @NotEmpty
        List<@NotNull @Valid OrderItemRequest> items,

        @NotNull(message = "shipping address is required")
        @Valid
        OrderAddressRequest shippingAddress,

        @Valid
        OrderAddressRequest billingAddress
) {
}
