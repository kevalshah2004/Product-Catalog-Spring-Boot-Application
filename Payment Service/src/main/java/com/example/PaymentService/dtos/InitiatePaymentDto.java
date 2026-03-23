package com.example.PaymentService.dtos;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InitiatePaymentDto {
    Long amount;
    String orderId;
    String phoneNo;
    String name;
    String email;
}
