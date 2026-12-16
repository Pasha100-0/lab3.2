package servise.impl;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SmsNotification implements NotificationServise {
    @Override
    public void sendNotification(String message, String recipient) {
        System.out.printf("[SMS] На номер [%s] отправлено сообщение: %s%n", recipient, message);
    }
}
