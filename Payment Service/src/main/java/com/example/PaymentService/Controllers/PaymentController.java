package com.example.PaymentService.Controllers;


import com.example.PaymentService.dtos.InitiatePaymentDto;
import com.example.PaymentService.services.IPaymentService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    @Autowired
    private IPaymentService paymentService;



    @PostMapping
    public String initiatePayment(@RequestBody InitiatePaymentDto initiatePaymentDto) throws RazorpayException, JsonProcessingException {
        return paymentService.initiatePayment(
                initiatePaymentDto.getAmount(),
                initiatePaymentDto.getOrderId(),
                initiatePaymentDto.getPhoneNo(),
                initiatePaymentDto.getName(),
                initiatePaymentDto.getEmail());
    }
}
