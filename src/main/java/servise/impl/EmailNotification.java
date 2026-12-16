package servise.impl;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EmailNotification implements NotificationServise {
    @Override
    public void sendNotification(String message, String recipient) {
        System.out.printf("На адрес <%s> отправлено письмо: %s%n", recipient, message);
    }
}
