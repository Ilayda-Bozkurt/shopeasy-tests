package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Task 5 – Mocks & Stubs (Chapter 6)
 */
@ExtendWith(MockitoExtension.class)
class OrderProcessorMockTest {

    @Mock
    private InventoryService inventoryService;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private OrderProcessor orderProcessor;

    private ShoppingCart cart;
    private Product widget;

    @BeforeEach
    void setUp() {
        cart = new ShoppingCart();
        widget = new Product("P001", "Widget", 25.0, 100);
    }

    /**
     * Scenario 1: Happy Path - Inventory available, Payment successful -> Order
     * created
     */
    @Test
    void process_inventoryOkAndPaymentOk_returnsOrder() {
        cart.addItem(widget, 2); // Total: 50.0

        // Defining behaviors (Stubbing)
        when(inventoryService.isAvailable(widget, 2)).thenReturn(true);
        when(paymentGateway.charge("cust-123", 50.0)).thenReturn(true);

        Order order = orderProcessor.process("cust-123", cart);

        assertThat(order).isNotNull();
        assertThat(order.getTotal()).isEqualTo(50.0);
        // Verify that the payment gateway was actually called
        verify(paymentGateway).charge("cust-123", 50.0);
    }

    /**
     * Scenario 2: Inventory Failure - Payment should never be called if stock is
     * unavailable
     */
    @Test
    void process_inventoryNotAvailable_returnsNullAndNeverCharges() {
        cart.addItem(widget, 10);

        // Stubbing inventory to return false
        when(inventoryService.isAvailable(widget, 10)).thenReturn(false);

        Order order = orderProcessor.process("cust-123", cart);

        assertThat(order).isNull();
        // CRITICAL: If inventory is missing, charge() must never be invoked
        verify(paymentGateway, never()).charge(anyString(), anyDouble());
    }

    /**
     * Scenario 3: Payment Failure - Inventory exists but bank declines the
     * transaction
     */
    @Test
    void process_paymentFails_returnsNull() {
        cart.addItem(widget, 1); // 25.0

        when(inventoryService.isAvailable(widget, 1)).thenReturn(true);
        // Stubbing payment to return false
        when(paymentGateway.charge("cust-123", 25.0)).thenReturn(false);

        Order order = orderProcessor.process("cust-123", cart);

        assertThat(order).isNull();
    }

    /**
     * Scenario 4: Partial Quantity - Order should be cancelled if any item is out
     * of stock
     */
    @Test
    void process_partialInventoryFailure_returnsNull() {
        Product gadget = new Product("P002", "Gadget", 10.0, 5);
        cart.addItem(widget, 1); // In stock
        cart.addItem(gadget, 2); // Out of stock

        when(inventoryService.isAvailable(widget, 1)).thenReturn(true);
        when(inventoryService.isAvailable(gadget, 2)).thenReturn(false);

        Order order = orderProcessor.process("cust-123", cart);

        assertThat(order).isNull();
        // Verify that no charge was made since one item was missing
        verify(paymentGateway, never()).charge(anyString(), anyDouble());
    }
}