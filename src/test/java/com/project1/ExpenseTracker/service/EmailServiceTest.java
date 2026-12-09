package com.project1.ExpenseTracker.service;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;

class EmailServiceTest {
    @Test
    void rejectedWelcomeEmailDoesNotInterruptRegistration() {
        JavaMailSender sender = mock(JavaMailSender.class);
        MimeMessage message = new MimeMessage((Session) null);
        when(sender.createMimeMessage()).thenReturn(message);
        doThrow(new MailSendException("Recipient rejected")).when(sender).send(message);

        assertDoesNotThrow(() -> new EmailService(sender)
                .sendWelcomeEmail("member@example.org", "member"));
        verify(sender).send(message);
    }
}
