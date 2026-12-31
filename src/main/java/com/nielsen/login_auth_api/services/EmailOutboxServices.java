package com.nielsen.login_auth_api.services;

import com.nielsen.login_auth_api.model.entities.EmailOutbox;
import com.nielsen.login_auth_api.model.enums.EmailStatus;
import com.nielsen.login_auth_api.repository.EmailOutboxRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class EmailOutboxServices {

    private final EmailOutboxRepository repository;

    public EmailOutboxServices(EmailOutboxRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void enfileirar(String destinatario, String assunto, String corpoHtml) {
        EmailOutbox outbox = new EmailOutbox(destinatario, assunto, corpoHtml, 5);
        repository.save(outbox);
    }

    @Transactional
    public EmailOutbox salvarEmail(EmailOutbox email) {
        return this.repository.save(email);
    }

    @Transactional
    public int recuperarEmailsPresos(EmailStatus statusProcessing,
                                     EmailStatus statusPending,
                                     EmailStatus statusFailed,
                                     Instant limiteTempo,
                                     Instant agora) {

        return this.repository.recuperarEmailsPresos(statusProcessing, statusPending, statusFailed, limiteTempo, agora);
    }
}