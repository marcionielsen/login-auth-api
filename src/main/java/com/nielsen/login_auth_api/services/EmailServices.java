package com.nielsen.login_auth_api.services;

import com.nielsen.login_auth_api.model.dtos.MailBody;
import com.nielsen.login_auth_api.model.entities.EmailOutbox;
import com.nielsen.login_auth_api.model.enums.EmailStatus;
import com.nielsen.login_auth_api.repository.EmailOutboxRepository;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
public class EmailServices {

    private static final int TAMANHO_LOTE = 20;

    @Value("${spring.mail.username}")
    private String userName;

    @Autowired
    private EmailOutboxRepository repository;

    private final JavaMailSender mailSender;

    public EmailServices(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendSimpleMessage(MailBody mailBody) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(this.userName);
        message.setTo(mailBody.addressTo());
        message.setSubject(mailBody.subject());
        message.setText(mailBody.textMessage());

        this.mailSender.send(message);
    }

    public List<EmailOutbox> buscarPendentesParaEnvio(EmailStatus status,
                                                      Instant agora) {

        return this.repository.buscarPendentesParaEnvio(
                EmailStatus.PENDING,
                Instant.now(),
                PageRequest.of(0, TAMANHO_LOTE));
    }

    public EmailOutbox enviarEmail(EmailOutbox email) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(email.getDestinatario());
            helper.setSubject(email.getAssunto());
            helper.setText(email.getCorpoHtml(), true);

            mailSender.send(message);
            log.info("E-mail {} enviado com sucesso para {}", email.getId(), email.getDestinatario());

            email.marcarComoEnviado();

        } catch (Exception ex) {
            log.warn("Falha ao enviar e-mail {} (tentativa {}/{}). Próxima tentativa: {}",
                    email.getId(),
                    email.getTentativas(),
                    email.getMaxTentativas(),
                    email.getProximaTentativa());

            email.registrarFalha(ex.getMessage());
        }

        return email;
    }
}
