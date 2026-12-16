package billing;

import exception.DuplicateSubscriptionException;
import exception.InsufficientFundsException;
import exception.SubscriptionNotFoundException;
import model.BillingStatistics;
import model.Clouds;
import model.Tariff;
import servise.impl.ContactPr;
import servise.impl.NotificationServise;
import lombok.RequiredArgsConstructor;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class Billing {
    private final NotificationServise notificationServise;
    private final Map<String, Clouds> database = new HashMap<>();
    private final Map<String, Double> balances = new HashMap<>();

    public void registerSubscription(String email, Clouds cloud, double balance)
            throws DuplicateSubscriptionException {
        ContactPr.validateEmail(email);
        validateRegistrationData(cloud, balance);

        if (database.containsKey(email)) {
            throw new DuplicateSubscriptionException("Пользователь с таким email уже существует: " + email);
        }

        database.put(email, cloud);
        balances.put(email, balance);
    }

    public boolean processPaymentByEmail(String email)
            throws InsufficientFundsException, SubscriptionNotFoundException {
        ContactPr.validateEmail(email);
        return processPayment(email);
    }

    public void registerSubscriptionByPhone(String phone, Clouds cloud, double balance)
            throws DuplicateSubscriptionException {
        String normalizedPhone = ContactPr.normalizePhone(phone);
        if (!ContactPr.valPhone(normalizedPhone)) {
            throw new IllegalArgumentException("Некорректный формат телефона: ожидается +7 или 8 и 10 цифр");
        }
        validateRegistrationData(cloud, balance);

        if (database.containsKey(normalizedPhone)) {
            throw new DuplicateSubscriptionException("Пользователь с таким телефоном уже существует!");
        }

        database.put(normalizedPhone, cloud);
        balances.put(normalizedPhone, balance);
    }

    public boolean processPaymentByPhone(String phone)
            throws InsufficientFundsException, SubscriptionNotFoundException {
        String normalizedPhone = ContactPr.normalizePhone(phone);
        if (!ContactPr.valPhone(normalizedPhone)) {
            throw new IllegalArgumentException("Некорректный формат телефона: ожидается +7 или 8 и 10 цифр");
        }
        return processPayment(normalizedPhone);
    }

    private boolean processPayment(String contact)
            throws InsufficientFundsException, SubscriptionNotFoundException {
        Clouds cloud = database.get(contact);
        if (cloud == null) {
            throw new SubscriptionNotFoundException("Подписка для контакта " + contact + " не найдена");
        }

        double price = cloud.calculateBillingPrice();
        double balance = balances.get(contact);
        if (balance < price) {
            throw new InsufficientFundsException(
                    "Недостаточно средств! Баланс: " + balance + ", требуется: " + price);
        }

        double newBalance = balance - price;
        balances.put(contact, newBalance);
        notificationServise.sendNotification(
                String.format("Подписка успешно оплачена. Остаток на балансе: %.2f", newBalance), contact);
        return true;
    }

    private void validateRegistrationData(Clouds cloud, double balance) {
        if (cloud == null) {
            throw new IllegalArgumentException("Подписка не может быть null");
        }
        if (!Double.isFinite(balance) || balance < 0) {
            throw new IllegalArgumentException("Баланс должен быть конечным неотрицательным числом");
        }
    }

    public Map<String, Clouds> getDatabase() {
        return Collections.unmodifiableMap(database);
    }

    public double getBalance(String contact) throws SubscriptionNotFoundException {
        Double balance = balances.get(contact);
        if (balance == null) {
            throw new SubscriptionNotFoundException("Контакт " + contact + " не найден в базе");
        }
        return balance;
    }

    public List<Clouds> findVipClients(double minimumAmount) {
        return database.values().stream()
                .filter(cloud -> cloud.calculateBillingPrice() > minimumAmount)
                .toList();
    }

    public double calculateTotalRevenue() {
        return database.values().stream()
                .mapToDouble(Clouds::calculateBillingPrice)
                .sum();
    }

    public long countSubscriptionsByTariff(Tariff tariff) {
        if (tariff == null) {
            return 0;
        }
        return database.values().stream()
                .filter(cloud -> cloud.getTariff() == tariff)
                .count();
    }

    public Map<Tariff, List<Clouds>> groupSubscriptionsByTariff() {
        return database.values().stream()
                .collect(Collectors.groupingBy(Clouds::getTariff));
    }

    public BillingStatistics calculateStatistics() {
        long total = database.values().stream().count();
        long premium = countSubscriptionsByTariff(Tariff.PREMIUM);
        double revenue = calculateTotalRevenue();
        return new BillingStatistics(total, premium, revenue);
    }
}
