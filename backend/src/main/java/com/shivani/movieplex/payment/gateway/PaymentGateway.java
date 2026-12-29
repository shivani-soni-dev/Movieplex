package com.shivani.movieplex.payment.gateway;

public interface PaymentGateway {

    String getProviderName();

    String generatePaymentId();

    PaymentGatewayResult processPayment(boolean successful);

}
