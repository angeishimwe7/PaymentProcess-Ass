package com.example.payment.paymentprocessor.Entity;

import lombok.Data;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class CachedResponse {
    

    private String requestHash;
    private String response;
    private Long createdAt;
}
