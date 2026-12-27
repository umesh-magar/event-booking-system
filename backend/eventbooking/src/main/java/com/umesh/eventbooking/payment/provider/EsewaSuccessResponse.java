package com.umesh.eventbooking.payment.provider;

import com.fasterxml.jackson.annotation.JsonProperty;

public record EsewaSuccessResponse(
        @JsonProperty("transaction_code")
        String transactionCode,
        String status,
        @JsonProperty("total_amount")
        String totalAmount,
        @JsonProperty("transaction_uuid")
        String transactionUuid,
        @JsonProperty("product_code")
        String productCode,
        @JsonProperty("sign_field_names")
        String signFieldNames,
        String signature
) {
}
