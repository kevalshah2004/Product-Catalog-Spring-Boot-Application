package com.example.PaymentService.services;

import com.example.PaymentService.paymentgateways.IPaymentGateway;
import com.example.PaymentService.paymentgateways.PaymentGatewayChooserStrategy;
import com.razorpay.RazorpayException;
import org.springframework.stereotype.Service;

@Service
public class PaymentService implements  IPaymentService {
    private final PaymentGatewayChooserStrategy paymentGatewayChooserStrategy;

    public PaymentService(PaymentGatewayChooserStrategy paymentGatewayChooserStrategy) {
        this.paymentGatewayChooserStrategy = paymentGatewayChooserStrategy;
    }

    @Override
    public String initiatePayment(Long amount, String orderId, String phoneNo, String name, String email) throws RazorpayException {
        IPaymentGateway paymentGateway = paymentGatewayChooserStrategy.getBestPaymentGateway();
        return paymentGateway.getPaymentLink(amount, orderId, phoneNo, name, email);
    }
}
