package com.manthhan.booking;

import com.manthhan.booking.exceptions.PaymentException;
import com.manthhan.booking.models.Booking;
import com.manthhan.booking.models.BookingStatus;
import com.manthhan.booking.repositories.DataStore;
import com.manthhan.booking.services.PaymentService;
import com.manthhan.booking.services.paymentmethods.CardPayment;
import com.manthhan.booking.services.paymentmethods.NetBankingPayment;
import com.manthhan.booking.services.paymentmethods.PaymentMethod;
import com.manthhan.booking.services.paymentmethods.PaymentResult;
import com.manthhan.booking.services.paymentmethods.UPIPayment;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Year;

import static org.junit.jupiter.api.Assertions.*;

class PaymentMethodsTest {

    @Test
    @Tag("basic")
    @Tag("baseline")
    void testAllMethodsImplementCommonInterface() {
        assertTrue(PaymentMethod.class.isAssignableFrom(CardPayment.class));
        assertTrue(PaymentMethod.class.isAssignableFrom(UPIPayment.class));
        assertTrue(PaymentMethod.class.isAssignableFrom(NetBankingPayment.class));
    }

    @Test
    @Tag("basic")
    @Tag("baseline")
    void testCardPaymentSuccess() {
        PaymentResult result = new CardPayment("4111111111111111", 12, Year.now().getValue() + 5, "123").pay(100.0);
        assertTrue(result.success());
        assertNotNull(result.transactionId());
        assertFalse(result.transactionId().isEmpty());
    }

    @Test
    @Tag("validation")
    @Tag("baseline")
    void testCardPaymentRejectsInvalidNumber() {
        CardPayment card = new CardPayment("1234", 12, Year.now().getValue() + 5, "123");
        assertThrows(PaymentException.class, () -> card.pay(100.0));
    }

    @Test
    @Tag("validation")
    @Tag("baseline")
    void testCardPaymentRejectsExpiredCard() {
        CardPayment card = new CardPayment("4111111111111111", 1, 2000, "123");
        assertThrows(PaymentException.class, () -> card.pay(100.0));
    }

    @Test
    @Tag("basic")
    @Tag("baseline")
    void testCardPaymentRefund() {
        CardPayment card = new CardPayment("4111111111111111", 12, Year.now().getValue() + 5, "123");
        PaymentResult result = card.pay(100.0);
        assertTrue(card.refund(result.transactionId()));
        assertThrows(PaymentException.class, () -> card.refund(""));
    }

    @Test
    @Tag("business")
    void testUpiPaymentValidVpaSucceeds() {
        PaymentResult result = new UPIPayment("alice@oksbi").pay(50.0);
        assertTrue(result.success());
        assertNotNull(result.transactionId());
        assertFalse(result.transactionId().isEmpty());
    }

    @Test
    @Tag("business")
    void testUpiPaymentRejectsInvalidVpa() {
        UPIPayment upi = new UPIPayment("not-a-vpa");
        assertThrows(PaymentException.class, () -> upi.pay(50.0));
    }

    @Test
    @Tag("business")
    void testUpiPaymentRefund() {
        UPIPayment upi = new UPIPayment("alice@oksbi");
        PaymentResult result = upi.pay(50.0);
        assertTrue(upi.refund(result.transactionId()));
        assertThrows(PaymentException.class, () -> upi.refund(""));
    }

    @Test
    @Tag("business")
    void testNetBankingPaymentValidBankSucceeds() {
        PaymentResult result = new NetBankingPayment("HDFC").pay(75.0);
        assertTrue(result.success());
        assertNotNull(result.transactionId());
        assertFalse(result.transactionId().isEmpty());
    }

    @Test
    @Tag("business")
    void testNetBankingPaymentRejectsUnknownBank() {
        NetBankingPayment netBanking = new NetBankingPayment("FAKEBANK");
        assertThrows(PaymentException.class, () -> netBanking.pay(75.0));
    }

    @Test
    @Tag("business")
    void testNetBankingPaymentRefund() {
        NetBankingPayment netBanking = new NetBankingPayment("HDFC");
        PaymentResult result = netBanking.pay(75.0);
        assertTrue(netBanking.refund(result.transactionId()));
        assertThrows(PaymentException.class, () -> netBanking.refund(""));
    }

    @Test
    @Tag("business")
    @Tag("baseline")
    void testPaymentServiceConfirmsBookingViaMethod() {
        DataStore store = new DataStore();
        PaymentService paymentService = new PaymentService(store);
        Booking booking = new Booking("res-1", "seat-1", "evt-1", "user-1", 100.0);
        store.addBooking(booking);

        CardPayment card = new CardPayment("4111111111111111", 12, Year.now().getValue() + 5, "123");
        paymentService.processPayment(booking.getId(), 100.0, card);

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
    }
}
