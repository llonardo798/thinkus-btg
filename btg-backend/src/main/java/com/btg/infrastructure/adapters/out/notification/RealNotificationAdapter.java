package com.btg.infrastructure.adapters.out.notification;

import com.btg.domain.model.Client;
import com.btg.domain.model.NotificationType;
import com.btg.domain.ports.out.NotificationPort;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Slf4j
@Component
@RequiredArgsConstructor
public class RealNotificationAdapter implements NotificationPort {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${btg.notification.twilio.account-sid}")
    private String twilioAccountSid;

    @Value("${btg.notification.twilio.auth-token}")
    private String twilioAuthToken;

    @Value("${btg.notification.twilio.phone-number}")
    private String twilioFromPhoneNumber;

    @Value("${btg.notification.default-email}")
    private String defaultToEmail;

    @Value("${btg.notification.default-phone}")
    private String defaultToPhone;

    /** Inicializa la configuración de Twilio para el envío de notificaciones */
    @PostConstruct
    public void init() {
        if (isTwilioConfigured()) {
            Twilio.init(twilioAccountSid, twilioAuthToken);
        }
    }

    /** Envía una notificación por el canal preferido del cliente (Email o SMS) */
    @Override
    public void sendNotification(Client client, String messageContent) {
        NotificationType preference = client.getNotificationPreference() != null ? client.getNotificationPreference() : NotificationType.EMAIL;
        
        if (preference == NotificationType.EMAIL) {
            sendEmail(client.getName(), defaultToEmail, messageContent);
        } else if (preference == NotificationType.SMS) {
            sendSms(client.getName(), defaultToPhone, messageContent);
        }
    }

    /** Realiza el envío de un correo electrónico a través del servidor SMTP configurado */
    private void sendEmail(String clientName, String toEmail, String content) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(fromEmail);
            mailMessage.setTo(toEmail);
            mailMessage.setSubject("BTG Pactual - Notificación de Fondo");
            mailMessage.setText(String.format("Hola %s,\n\n%s", clientName, content));
            
            mailSender.send(mailMessage);
            log.info("Email enviado exitosamente a {}", toEmail);
        } catch (Exception e) {
            log.error("Error enviando Email a {}: {}", toEmail, e.getMessage());
            log.info("Simulando envío de Email por error en configuración: {}", content);
        }
    }

    /** Envía un mensaje de texto SMS utilizando el servicio de Twilio */
    private void sendSms(String clientName, String toPhone, String content) {
        if (!isTwilioConfigured()) {
            log.warn("Twilio no está configurado (SID o Token faltante). Simulando SMS: {}", content);
            return;
        }
        
        try {
            Message message = Message.creator(
                    new PhoneNumber(toPhone),
                    new PhoneNumber(twilioFromPhoneNumber),
                    String.format("BTG Pactual: Hola %s, %s", clientName, content)
            ).create();
            
            log.info("SMS enviado exitosamente con Twilio SID: {}", message.getSid());
        } catch (Exception e) {
            log.error("Error enviando SMS vía Twilio: {}", e.getMessage());
            log.info("Simulando envío de SMS por error en configuración: {}", content);
        }
    }

    /** Verifica si las credenciales de Twilio están correctamente configuradas */
    private boolean isTwilioConfigured() {
        return twilioAccountSid != null && !twilioAccountSid.startsWith("ACxxxxx") &&
               twilioAuthToken != null && !twilioAuthToken.equals("your_auth_token");
    }
}
