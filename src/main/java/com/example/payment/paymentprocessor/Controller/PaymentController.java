package com.example.payment.paymentprocessor.Controller;

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.example.payment.paymentprocessor.Entity.PaymentRequest;
import com.example.payment.paymentprocessor.Service.PaymentService;
import org.springframework.web.bind.annotation.*;

@RestController
public class PaymentController {

    private final PaymentService service;
    public PaymentController (PaymentService service){
        this.service = service;
    }

    @PostMapping ("/process-payment")
    public ResponseEntity<?> processPayment(
        @RequestHeader("Idempotency-key")
        String key,

        @RequestBody PaymentRequest request
    )
    {
        try {
            String result = service.processPayment(key, request);

            Map<String, String> response = new HashMap<>();
            response.put("message", result);
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e){
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }
        catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong");
        } 
        
    }
    
}
