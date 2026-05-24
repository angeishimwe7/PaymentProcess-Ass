package com.example.payment.paymentprocessor.Entity;

import lombok.Data;



@Data
public class PaymentRequest {
    private int amount;
    private String currency;
    
}
