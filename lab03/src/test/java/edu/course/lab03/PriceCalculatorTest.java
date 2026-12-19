package edu.course.lab03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PriceCalculatorTest {

    @Test
    void noDiscountShouldReturnOriginalPrice() {
        DiscountPolicy policy = new NoDiscount();
        assertEquals(100.0, policy.apply(100.0), 1e-6);
        assertEquals(0.0, policy.apply(0.0), 1e-6);
    }

    @Test
    void noDiscountShouldThrowOnNegativePrice() {
        DiscountPolicy policy = new NoDiscount();
        assertThrows(IllegalArgumentException.class, () -> policy.apply(-10.0));
    }

    @Test
    void percentDiscountShouldCalculateCorrectly() {
        DiscountPolicy policy = new PercentDiscount(20.0);
        assertEquals(80.0, policy.apply(100.0), 1e-6);
    }

    @Test
    void percentDiscountShouldValidateArguments() {
        assertThrows(IllegalArgumentException.class, () -> new PercentDiscount(-5.0));
        assertThrows(IllegalArgumentException.class, () -> new PercentDiscount(105.0));

        DiscountPolicy policy = new PercentDiscount(10.0);
        assertThrows(IllegalArgumentException.class, () -> policy.apply(-1.0));
    }

    @Test
    void priceCalculatorShouldWorkWithInterchangeablePolicies() {
        PriceCalculator noDiscountCalc = new PriceCalculator(new NoDiscount());
        PriceCalculator percentCalc = new PriceCalculator(new PercentDiscount(20.0));

        assertEquals(100.0, noDiscountCalc.calculateFinalPrice(100.0), 1e-6);
        assertEquals(80.0, percentCalc.calculateFinalPrice(100.0), 1e-6);
    }
}
