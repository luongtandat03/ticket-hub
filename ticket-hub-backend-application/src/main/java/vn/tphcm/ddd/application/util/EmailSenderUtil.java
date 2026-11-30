/*
 * @ (#) EmailSenderUtil.java       1.0     9/21/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.util;
/*
 * @author: Luong Tan Dat
 * @date: 9/21/2026
 */

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import vn.tphcm.ddd.infrastructure.mq.email.EmailMQMessage;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "EMAIL-SENDER-UTIL")
public class EmailSenderUtil {
    private final SpringTemplateEngine templateEngine;

    private final JavaMailSender mailSender;
    private static final int EXPIRATION_MINUTES = 10;
    private static final String SUPPORT_EMAIL = "support.tickethub@gmail.com";

    @Value("${frontend.url}")
    private String frontendUrl;

    public void sendTextEmail(EmailMQMessage message) {
        Context context = new Context();

        switch (message.getEventType()) {
            case "VERIFY_EMAIL" -> {
                context.setVariable("verificationCode", message.getContent());
                context.setVariable("expirationMinutes", EXPIRATION_MINUTES);
                context.setVariable("supportEmail", SUPPORT_EMAIL);

                String htmlContent = templateEngine.process("send-otp", context);

                sendEmailHtml(message.getRecipient(), "Confirm Account", htmlContent);
            }

            case "RESET_PASSWORD" -> {
                context.setVariable("verificationCode", message.getContent());
                context.setVariable("expirationMinutes", EXPIRATION_MINUTES);
                context.setVariable("supportEmail", SUPPORT_EMAIL);

                context.setVariable("resetLink", frontendUrl + "/reset-password?email="
                        + URLEncoder.encode(message.getRecipient(), StandardCharsets.UTF_8)
                       + "&code=" + URLEncoder.encode(message.getContent(), StandardCharsets.UTF_8));

                String htmlContent = templateEngine.process("reset-password", context);

                sendEmailHtml(message.getRecipient(), "Reset Password", htmlContent);
            }

            case "PURCHASE" -> {
                if (message.getData() == null) {
                    throw new IllegalArgumentException("Data is null");
                }
                message.getData().forEach(context::setVariable);
                context.setVariable("supportEmail", SUPPORT_EMAIL);

                String htmlContent = templateEngine.process("ticket-purchase-success", context);
                sendEmailHtml(message.getRecipient(), "Purchase", htmlContent);
            }

            default -> sendEmailHtml(message.getRecipient(), "Error", message.getContent());

        }
    }

    private void sendEmailHtml(String to, String subject, String context) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(context, true);

            mailSender.send(mimeMessage);

        } catch (MessagingException e) {
            log.error("Email sending failed {}, {}", e, e.getMessage());
            throw new IllegalStateException("Email sending failed to " + to, e);
        }
    }
}
