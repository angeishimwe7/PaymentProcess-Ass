package com.example.payment.paymentprocessor.Service;

import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.example.payment.paymentprocessor.Entity.CachedResponse;
import com.example.payment.paymentprocessor.Entity.PaymentRequest;

@Service
public class PaymentService {
 
    private final ConcurrentHashMap<String, CachedResponse> 
    cache = new ConcurrentHashMap<>();

    public String processPayment(String key, PaymentRequest request) throws InterruptedException {
            String requestHash = request.getAmount() + "_" + request.getCurrency();

            long now = System.currentTimeMillis();

            //check if key exist
            if (cache.containsKey(key)){
                CachedResponse existing = cache.get(key);

                //TTL = 24 hrs
            if( now - existing.getCreatedAt() > 24 * 60 * 60 * 1000){
                cache.remove(key);
                System.out.println("Expired cache removed" + key);
            } 
            else {
            //same key + different payload
            if (!existing.getRequestHash().equals(requestHash)) {
                throw new RuntimeException("Idempotency key already used for a different request body");
            }
             
            //diplicate request
            return existing.getResponse();
        }
        
        }

        //simulate delay
        Thread.sleep(2000);

        String response = "Charged " + request.getAmount() + " " + request.getCurrency();

        CachedResponse cached = new CachedResponse (requestHash, response, System.currentTimeMillis());
        cache.put(key, cached);

        return response;

    }
}

