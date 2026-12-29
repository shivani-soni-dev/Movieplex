
package com.shivani.movieplex.payment.gateway;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class LocalPaymentGateway implements PaymentGateway {

    @Override
    public String getProviderName() {
        return "LOCAL";
    }

    @Override
    public String generatePaymentId() {
        return "LOCAL-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }

    @Override
    public PaymentGatewayResult processPayment(boolean successful) {

        String paymentId = generatePaymentId();

        String status = successful ? "SUCCESS" : "FAILED";

        return new PaymentGatewayResult(paymentId, status);
    }
}
