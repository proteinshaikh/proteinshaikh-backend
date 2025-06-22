package com.protein.proteinshaikh.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@Configuration
public class DevMailConfig {

    @Bean
    public JavaMailSender mailSender() {
        return new JavaMailSenderImpl() {
            @Override public void send(org.springframework.mail.SimpleMailMessage msg) {
                System.out.println("[DEV‑MAIL] To: " + String.join(",", msg.getTo())
                        + " | Subj: " + msg.getSubject()
                        + " | Text: " + msg.getText());
            }
        };
    }
}

