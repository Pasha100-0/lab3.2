package billing;

import exception.DuplicateSubscriptionException;
import exception.InsufficientFundsException;
import exception.InvalidSubscriptionException;
import exception.PromoCodeExpiredException;
import exception.SubscriptionNotFoundException;
import model.Option;
import model.PromoCode;
import model.Tariff;
import model.UserClouds;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import servise.impl.NotificationServise;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BillingTest {
    private Billing billing;

    @BeforeEach
    void setUp() {
        NotificationServise noOpNotification = (message, recipient) -> { };
        billing = new Billing(noOpNotification);
    }

    @Test
    void calculateBillingPriceIncludesTariffOptionsAndPromo() throws PromoCodeExpiredException {
        // Arrange
        UserClouds subscription = new UserClouds("Иван", 100.0, 100, 1, Tariff.PREMIUM);
        subscription.addOption(Option.builder().name("Резервное копирование").price(10.0).build());
        subscription.addOption(Option.builder().name("Поддержка").price(20.0).build());
        subscription.addPromo(PromoCode.builder()
                .code("student13")
                .discountPercent(50.0)
                .expirationDate(LocalDate.now().plusDays(10))
                .build());

        // Act
        double actualPrice = subscription.calculateBillingPrice();

        // Assert: (100 * 1.5 + 10 + 20) * 50% = 90
        assertEquals(90.0, actualPrice, 0.0001);
    }

    @Test
    void negativeSubscriptionPriceThrowsInvalidSubscriptionException() {
        // Arrange / Act / Assert
        assertThrows(InvalidSubscriptionException.class,
                () -> new UserClouds("Иван", -10.0, 100));
    }

    @Test
    void paymentForUnknownEmailThrowsSubscriptionNotFoundException() {
        // Arrange
        String unknownEmail = "missing@example.com";

        // Act / Assert
        assertThrows(SubscriptionNotFoundException.class,
                () -> billing.processPaymentByEmail(unknownEmail));
    }

    @Test
    void findVipClientsReturnsOnlySubscriptionsAboveThreshold() throws DuplicateSubscriptionException {
        // Arrange
        billing.registerSubscription("basic@example.com",
                new UserClouds("Базовый", 100.0, 100, 1, Tariff.STANDARD), 1_000.0);
        billing.registerSubscription("vip@example.com",
                new UserClouds("Премиум", 200.0, 512, 1, Tariff.STANDARD), 1_000.0);

        // Act
        var vipClients = billing.findVipClients(300.0);

        // Assert
        assertEquals(1, vipClients.size());
        assertEquals("Премиум", vipClients.get(0).getName());
    }

    @Test
    void calculateTotalRevenueSumsAllSubscriptions() throws DuplicateSubscriptionException {
        // Arrange
        billing.registerSubscription("one@example.com",
                new UserClouds("Первый", 100.0, 100), 1_000.0);
        billing.registerSubscription("two@example.com",
                new UserClouds("Второй", 100.0, 512), 1_000.0);
        billing.registerSubscription("three@example.com",
                new UserClouds("Третий", 50.0, 2048), 1_000.0);

        // Act
        double revenue = billing.calculateTotalRevenue();

        // Assert: 100 * 1 + 100 * 2 + 50 * 4 = 500
        assertEquals(500.0, revenue, 0.0001);
    }

    @Test
    void countSubscriptionsByTariffCountsOnlyPremium() throws DuplicateSubscriptionException {
        // Arrange
        billing.registerSubscription("premium1@example.com",
                new UserClouds("Премиум 1", 100.0, 100, 1, Tariff.PREMIUM), 10_000.0);
        billing.registerSubscription("premium2@example.com",
                new UserClouds("Премиум 2", 100.0, 100, 1, Tariff.PREMIUM), 10_000.0);
        billing.registerSubscription("standard@example.com",
                new UserClouds("Стандарт", 100.0, 100, 1, Tariff.STANDARD), 10_000.0);

        // Act
        long premiumCount = billing.countSubscriptionsByTariff(Tariff.PREMIUM);

        // Assert
        assertEquals(2, premiumCount);
    }

    @Test
    void duplicateEmailRegistrationThrowsException() throws DuplicateSubscriptionException {
        // Arrange
        billing.registerSubscription("same@example.com", new UserClouds("Первый", 100.0, 100), 1_000.0);

        // Act / Assert
        assertThrows(DuplicateSubscriptionException.class,
                () -> billing.registerSubscription("same@example.com",
                        new UserClouds("Второй", 200.0, 100), 1_000.0));
    }

    @Test
    void insufficientFundsDoesNotChangeBalance() throws DuplicateSubscriptionException, SubscriptionNotFoundException {
        // Arrange
        billing.registerSubscription("poor@example.com", new UserClouds("Клиент", 500.0, 100), 100.0);

        // Act / Assert
        assertThrows(InsufficientFundsException.class,
                () -> billing.processPaymentByEmail("poor@example.com"));
        assertEquals(100.0, billing.getBalance("poor@example.com"), 0.0001);
    }

    @Test
    void expiredPromoCodeIsRejected() {
        // Arrange
        UserClouds subscription = new UserClouds("Клиент", 100.0, 100);
        PromoCode expiredPromo = PromoCode.builder()
                .code("student13")
                .discountPercent(15.0)
                .expirationDate(LocalDate.now().minusDays(1))
                .build();

        // Act / Assert
        assertThrows(PromoCodeExpiredException.class, () -> subscription.addPromo(expiredPromo));
    }
}
