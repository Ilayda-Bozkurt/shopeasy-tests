package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 1 – Specification-Based Testing (Chapter 2)
 */
class PriceCalculatorSpecTest {

    private PriceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PriceCalculator();
    }

    /**
     * Partition: Zero Base Price
     * If the price is 0, the result should be 0 regardless of discount or tax.
     */
    @Test
    void zeroPriceAlwaysReturnsZero() {
        assertThat(calculator.calculate(0, 20, 10)).isEqualTo(0.0);
    }

    /**
     * Boundary: Discount Rate at 0% and 100%
     * Tests the boundary points for the discount rate.
     */
    @ParameterizedTest(name = "Boundary Discount: base=100, disc={0}, tax=0 => expected={1}")
    @CsvSource({
            "0.0,   100.0", // Lower bound: 0% discount (price remains same)
            "100.0, 0.0" // Upper bound: 100% discount (price becomes zero)
    })
    void discountBoundaries(double discount, double expected) {
        assertThat(calculator.calculate(100.0, discount, 0.0)).isEqualTo(expected);
    }

    /**
     * Boundary: Tax Rate at 0% and 100%
     * Tests the boundary points for the tax rate.
     */
    @ParameterizedTest(name = "Boundary Tax: base=100, disc=0, tax={0} => expected={1}")
    @CsvSource({
            "0.0,   100.0", // Lower bound: 0% tax (price remains same)
            "100.0, 200.0" // Upper bound: 100% tax (price doubles)
    })
    void taxBoundaries(double tax, double expected) {
        assertThat(calculator.calculate(100.0, 0.0, tax)).isEqualTo(expected);
    }

    /**
     * Partition: Typical Values (Domain Testing)
     * Covers normal shopping scenarios including on-point and off-point values.
     */
    @ParameterizedTest(name = "Typical Case {index}: base={0}, disc={1}%, tax={2}% => {3}")
    @CsvSource({
            // base, disc, tax, expected
            "100.0,  10.0,  20.0,  108.0", // 10% disc (90), 20% tax (90 * 1.2 = 108)
            "200.0,  5.0,   18.0,  224.2", // 5% disc (190), 18% tax (190 * 1.18 = 224.2)
            "1.0,    0.0,   0.0,   1.0", // Very small positive price
            "1000.0, 50.0,  10.0,  550.0", // Large price and 50% discount
            "100.0,  0.1,   0.0,   99.9", // Just above lower bound (off-point) discount
            "100.0,  99.9,  0.0,   0.1", // Just below upper bound (off-point) discount
            "10.0,   25.0,  100.0, 15.0" // Complex typical example
    })
    void typicalAndOffPointValues(double base, double disc, double tax, double expected) {
        assertThat(calculator.calculate(base, disc, tax)).isCloseTo(expected, within(0.001));
    }

    /**
     * Exception/Invalid Input Test
     * Handles erroneous cases such as negative base prices.
     */
    @Test
    void negativeBasePriceShouldBeHandled() {
        // Checking if system handles negative base prices gracefully (expecting 0 or
        // exception)
        double result = calculator.calculate(-100, 0, 0);
        assertThat(result).isLessThanOrEqualTo(0.0);
    }
}