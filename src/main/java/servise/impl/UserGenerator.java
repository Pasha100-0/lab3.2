package servise.impl;

import billing.Billing;
import exception.DuplicateSubscriptionException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import model.Option;
import model.Tariff;
import model.UserClouds;
import net.datafaker.Faker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

@Slf4j
@RequiredArgsConstructor
public class UserGenerator {
    private final Billing billing;

    private final Faker faker = new Faker(Locale.ENGLISH);
    private final Random random = new Random();

    private final List<Option> availableOptions = List.of(
            Option.builder().name("Резервное копирование").price(120.0).build(),
            Option.builder().name("Дополнительное хранилище").price(250.0).build(),
            Option.builder().name("Приоритетная поддержка").price(180.0).build(),
            Option.builder().name("Шифрование данных").price(90.0).build(),
            Option.builder().name("Защита от DDoS").price(300.0).build()
    );


    public int generateUsers(int amount) throws DuplicateSubscriptionException {
        if (amount < 0) {
            throw new IllegalArgumentException("Количество пользователей не может быть отрицательным");
        }

        Set<String> generatedEmails = new HashSet<>();
        int created = 0;
        while (created < amount) {
            String fullName = faker.name().fullName();
            String email = createUniqueEmail(faker.internet().emailAddress(), created);
            while (!generatedEmails.add(email)) {
                email = createUniqueEmail(faker.internet().emailAddress(), created + generatedEmails.size());
            }

            int[] storageOptions = {100, 512, 2048};
            int storage = storageOptions[random.nextInt(storageOptions.length)];
            int frequency = 1 + random.nextInt(12);
            double basePrice = 50 + random.nextInt(451);
            Tariff tariff = Tariff.values()[random.nextInt(Tariff.values().length)];

            UserClouds subscription = new UserClouds(fullName, basePrice, storage, frequency, tariff);
            int optionCount = random.nextInt(availableOptions.size() + 1);
            List<Option> shuffledOptions = new ArrayList<>(availableOptions);
            Collections.shuffle(shuffledOptions, random);
            shuffledOptions.stream()
                    .limit(optionCount)
                    .forEach(subscription::addOption);

            billing.registerSubscription(email, subscription, 100_000.0);
            created++;
        }

        log.info("Сгенерировано и зарегистрировано {} уникальных пользователей", created);
        return created;
    }

    private String createUniqueEmail(String fakerEmail, int index) {
        int atIndex = fakerEmail.indexOf('@');
        if (atIndex <= 0 || atIndex == fakerEmail.length() - 1) {
            return "generated.user." + index + "@example.com";
        }
        String localPart = fakerEmail.substring(0, atIndex).replaceAll("[^A-Za-z0-9._+-]", "");
        String domain = fakerEmail.substring(atIndex + 1).replaceAll("[^A-Za-z0-9.-]", "");
        if (localPart.isBlank() || domain.isBlank()) {
            return "generated.user." + index + "@example.com";
        }
        return localPart + "." + index + "@" + domain;
    }
}
