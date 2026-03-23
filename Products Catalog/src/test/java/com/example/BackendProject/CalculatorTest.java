package com.example.BackendProject;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorTest {

    @Test
    public void AddOn2Integers_RunSuccessfully(){
        Calculator calculator = new Calculator();
        int r = calculator.add(2,3);
        assert(r==5);
    }

    @Test
    public void divideBy0_throwsException(){
        Calculator calculator = new Calculator();
        assertThrows(ArithmeticException.class, () -> calculator.divide(1, 0));
    }

}