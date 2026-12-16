import billing.Billing;
import model.BillingStatistics;
import model.Clouds;
import model.Tariff;
import servise.impl.EmailNotification;
import servise.impl.UserGenerator;
import exception.DuplicateSubscriptionException;
import exception.InsufficientFundsException;
import exception.InvalidEmailException;
import exception.InvalidPromoCodeException;
import exception.InvalidSubscriptionException;
import exception.PromoCodeExpiredException;
import exception.SubscriptionNotFoundException;
import model.PromoCode;
import model.UserClouds;
import servise.impl.SmsNotification;
import servise.impl.ContactPr;
import java.time.LocalDate;
import java.util.Scanner;
import java.util.Locale;

public class Servise {
    public static void main(String[] args) throws Exception {
        System.out.println("Clouds");
        Billing billing = new Billing(new EmailNotification());
        UserGenerator generator = new UserGenerator(billing);

        int generatedCount = generator.generateUsers(50);
        System.out.println("\nГенерация данных Datafaker");
        System.out.println("Зарегистрировано пользователей: " + generatedCount);
        System.out.println("Записей в HashMap: " + billing.getDatabase().size());

        System.out.println("\n2. Аналитика Stream API");
        double vipThreshold = 2_000.0;
        var vipClients = billing.findVipClients(vipThreshold);
        System.out.printf("VIP-подписки дороже %.2f: %d%n", vipThreshold, vipClients.size());
        System.out.printf("Общая выручка: %.2f%n", billing.calculateTotalRevenue());
        System.out.println("Подписок PREMIUM: " + billing.countSubscriptionsByTariff(Tariff.PREMIUM));

        System.out.println("\nГруппировка по тарифам:");
        billing.groupSubscriptionsByTariff().forEach((tariff, subscriptions) ->
                System.out.printf("%-10s : %d%n", tariff, subscriptions.size()));

        System.out.println("\nПервые пять VIP-подписок:");
        vipClients.stream().limit(5).forEach(subscription ->
                System.out.printf("%s | %s | итоговая цена: %.2f%n",
                        subscription.getName(), subscription.getTariff(), subscription.calculateBillingPrice()));

        BillingStatistics statistics = billing.calculateStatistics();
        System.out.println("\nИтоговая статистика: " + statistics);

        System.out.println("\nПроверка расчёта стоимости корпоративной подписки:");
        Clouds corporateExample = new model.CorpClouds("Демо-компания", 500.0, 512, Tariff.PREMIUM);
        System.out.printf("Стоимость корпоративной подписки: %.2f%n", corporateExample.calculateBillingPrice());
        runManualTests(billing);
        System.out.println("\nПрограмма завершена успешно.");
    }

    private static void runManualTests(Billing emailBilling) {
        try (Scanner sc = new Scanner(System.in)) {


            runEmailTest(emailBilling, sc);

            runPhoneTest(sc);

        }
    }


    private static void runEmailTest(Billing billing, Scanner sc) {

        System.out.println("\nРегистрация по Email");

        System.out.print("Введите Email: ");
        String email = sc.nextLine().trim();
        ContactPr.validateEmail(email);
        try {
            // Создание подписки
            UserClouds cloud =
                    createManualSubscription(sc, "Ручной пользователь");

            // Ввод баланса
            double balance = readDouble(
                    sc, "Введите баланс для оплаты: ");

            // Регистрация пользователя
            billing.registerSubscription(email, cloud, balance);

            System.out.println("Пользователь успешно зарегистрирован!");

            System.out.printf("Стоимость подписки: %.2f%n",
                    cloud.calculateBillingPrice());

        } catch (DuplicateSubscriptionException |
                 InvalidEmailException |
                 InvalidSubscriptionException |
                 IllegalArgumentException e) {

            System.err.println("ОШИБКА РЕГИСТРАЦИИ: " + e.getMessage());
            return;
        }

        String payEmail = email;

        try {
            boolean success = billing.processPaymentByEmail(payEmail);

            if (success) {
                System.out.println("Оплата по Email прошла успешно!");

                System.out.printf("Остаток баланса: %.2f%n",
                        billing.getBalance(payEmail));
            }

        } catch (InsufficientFundsException |
                 SubscriptionNotFoundException |
                 InvalidEmailException e) {

            System.err.println("ОШИБКА ОПЛАТЫ: " + e.getMessage());
            System.out.println("Оплата не проведена.");
        }
    }


    private static void runPhoneTest(Scanner sc) {

        System.out.println("\nРегистрация по телефону");

        // Отдельный Billing для SMS-уведомлений
        Billing smsBilling = new Billing(new SmsNotification());

        System.out.print("Введите номер телефона: ");
        String phone = sc.nextLine().trim();
        ContactPr.validatePhone(phone);
        try {
            // Создание подписки
            UserClouds cloud =
                    createManualSubscription(sc, "Пользователь по SMS");

            // Ввод баланса
            double balance = readDouble(
                    sc, "Введите баланс для оплаты: ");

            // Регистрация пользователя
            smsBilling.registerSubscriptionByPhone(
                    phone, cloud, balance);

            System.out.println("Пользователь успешно зарегистрирован!");

            System.out.printf("Стоимость подписки: %.2f%n",
                    cloud.calculateBillingPrice());

        } catch (DuplicateSubscriptionException |
                 InvalidSubscriptionException |
                 IllegalArgumentException e) {

            System.err.println("ОШИБКА РЕГИСТРАЦИИ: " + e.getMessage());
            return;
        }


        String payPhone = phone;

        try {
            boolean success =
                    smsBilling.processPaymentByPhone(payPhone);

            if (success) {
                System.out.println("Оплата по телефону прошла успешно!");

                System.out.printf("Остаток баланса: %.2f%n",
                        smsBilling.getBalance(
                                ContactPr.normalizePhone(payPhone)));
            }

        } catch (InsufficientFundsException |
                 SubscriptionNotFoundException |
                 IllegalArgumentException e) {

            System.err.println("ОШИБКА ОПЛАТЫ: " + e.getMessage());
            System.out.println("Оплата не проведена.");
        }
    }


    private static UserClouds createManualSubscription(
            Scanner sc, String userName) {

        System.out.print("Введите базовую стоимость подписки: ");
        double price = readDouble(sc, "");

        System.out.print(
                "Введите объем хранилища (100 / 512 / 2048): ");
        int gb = readInt(sc, "");

        System.out.print("Введите частоту (frequency): ");
        int frequency = readInt(sc, "");
        UserClouds cloud = new UserClouds(
                userName,
                price,
                gb,
                frequency
        );

        System.out.println("Подписка создана.");

        // Применение промокода
        System.out.print(
                "Введите промокод: ");

        String promoCode = sc.nextLine().trim();
        System.out.println("\n");
        if (!promoCode.isEmpty()) {

            try {
                PromoCode promo = PromoCode.builder()
                        .code(promoCode)
                        .discountPercent(50)
                        .expirationDate(LocalDate.now().plusDays(10))
                        .build();

                cloud.addPromo(promo);

                System.out.println("Промокод успешно применён!");

            } catch (InvalidPromoCodeException |
                     PromoCodeExpiredException e) {

                System.err.println("неверный промокод: " + e.getMessage());
            }
        }

        return cloud;
    }

    private static double readDouble(Scanner sc, String message) {
        System.out.print(message);
        return Double.parseDouble(
                sc.nextLine().trim().replace(',', '.'));
    }

    private static int readInt(Scanner sc, String message) {
        System.out.print(message);
        return Integer.parseInt(sc.nextLine().trim());
    }

}
