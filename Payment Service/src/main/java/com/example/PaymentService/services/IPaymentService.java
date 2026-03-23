package com.example.PaymentService.services;

import com.razorpay.RazorpayException;

public interface IPaymentService {
    public String initiatePayment(Long amount, String orderId, String phoneNo, String name, String email) throws RazorpayException;
}
