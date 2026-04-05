package com.hotel_management.service;

import com.hotel_management.constant.EmailTemplates;
import com.hotel_management.dto.response.BookingMailResponse;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {

    private static final String NAME = "fullName";

    @Value("${app.security.user.email}")
    private String email;

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    @Async
    public void sendEmailVerification(
            String toEmail,
            String fullName,
            String emailVerificationLink
    ) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        final String template = EmailTemplates.VERIFICATION_EVENT.getTemplate();
        final String subject = EmailTemplates.VERIFICATION_EVENT.getSubject();

        Map<String, Object> variable = new HashMap<>();
        variable.put(NAME, fullName);
        variable.put("verificationLink", emailVerificationLink);

        Context context = new Context();
        context.setVariables(variable);

        try {
            String htmlTemplate = templateEngine.process(template, context);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setFrom(email);
            helper.setText(htmlTemplate, true);
            mailSender.send(message);
        } catch (MessagingException exception) {
            log.warn("WARNING- Can not send email during verification user register processing to:  {}", toEmail);
        } catch (Exception exception) {
            log.error("Error Occurs During Mail Sending verification user register: {}", exception.getMessage(), exception);
        }
    }

    @Async
    public void sendResetPasswordLink(
            String toEmail,
            String fullName,
            String resetPasswordLink
    ) {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        final String template = EmailTemplates.PASSWORD_RESET_EVENT.getTemplate();
        final String subject = EmailTemplates.PASSWORD_RESET_EVENT.getSubject();

        Map<String, Object> variable = new HashMap<>();
        variable.put(NAME, fullName);
        variable.put("resetPasswordLink", resetPasswordLink);

        Context context = new Context();
        context.setVariables(variable);

        try {
            String htmlTemplate = templateEngine.process(template, context);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setFrom(email);
            helper.setText(htmlTemplate, true);
            mailSender.send(message);
        } catch (MessagingException exception) {
            log.warn("WARNING- Can not send email during reset user password processing to:  {}", toEmail);
        } catch (Exception exception) {
            log.error("Error Occurs During Mail Sending reset user password: {}", exception.getMessage(), exception);
        }
    }

    @Async
    public void sendBookingInformation(
            BookingMailResponse bookingMailResponse
    ) {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        final String template = EmailTemplates.BOOKING_EVENT.getTemplate();
        final String subject = EmailTemplates.BOOKING_EVENT.getSubject();

        Map<String, Object> map = new HashMap<>();
        map.put("checkInDate", bookingMailResponse.getCheckInData());
        map.put("checkOutData", bookingMailResponse.getCheckOutData());
        map.put("roomName", bookingMailResponse.getRoomType());
        map.put("guestCount", bookingMailResponse.getTotalNumberOfGuest());
        map.put(NAME, bookingMailResponse.getFullName());
        map.put("confirmationCode", bookingMailResponse.getBookingConfirmationCode());
        map.put("totalPrice", bookingMailResponse.getPrice());

        Context context = new Context();
        context.setVariables(map);

        try {
            String htmlTemplate = templateEngine.process(template, context);
            helper.setTo(bookingMailResponse.getToEmail());
            helper.setSubject(subject);
            helper.setFrom(email);
            helper.setText(htmlTemplate, true);
            mailSender.send(message);
        } catch (MessagingException exception) {
            log.warn("WARNING- Can not send email during booking confirmation processing to:  {}", bookingMailResponse.getToEmail());
        }
    }
}
