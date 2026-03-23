package com.example.PaymentService.paymentgateways;

import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;

public interface IPaymentGateway {
    String getPaymentLink(Long amount, String orderId, String phoneNo, String name, String email) throws RazorpayException;
}
