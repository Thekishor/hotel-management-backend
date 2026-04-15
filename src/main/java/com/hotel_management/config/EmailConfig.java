package com.hotel_management.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
public class EmailConfig {

    @Value("${app.security.mail.hostname}")
    private String hostname;

    @Value("${app.security.mail.port}")
    private int port;

    @Value("${app.security.mail.username}")
    private String username;

    @Value("${app.security.mail.password}")
    private String password;

    @Value("${app.security.user.email}")
    private String email;

    @Bean
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl javaMailSender = new JavaMailSenderImpl();
        javaMailSender.setHost(hostname);
        javaMailSender.setPort(port);
        javaMailSender.setUsername(username);
        javaMailSender.setPassword(password);

        Properties properties = javaMailSender.getJavaMailProperties();
        properties.put("mail.transport.protocol", "SMTP");
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true"); // starttls = start transport layer security to secure encryption
        properties.put("mail.debug", "true");
        properties.put("mail.smtp.from", email);

        return javaMailSender;
    }
}
