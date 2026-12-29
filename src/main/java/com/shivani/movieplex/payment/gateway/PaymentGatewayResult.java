
package com.shivani.movieplex.payment.gateway;

public record PaymentGatewayResult(
        String providerPaymentId,
        String status
) {
}
