package com.nielsen.login_auth_api.infra.quartz.jobs;

import com.nielsen.login_auth_api.model.entities.EmailOutbox;
import com.nielsen.login_auth_api.model.enums.EmailStatus;
import com.nielsen.login_auth_api.services.EmailOutboxServices;import com.nielsen.login_auth_api.services.EmailServices;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@DisallowConcurrentExecution
public class EnviarEmailJob implements Job {

    @Autowired
    private EmailServices emailServices;

    @Autowired
    private EmailOutboxServices emailOutboxServices;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        List<EmailOutbox> pendentes = emailServices.buscarPendentesParaEnvio(
                EmailStatus.PENDING,
                Instant.now());

        if (pendentes.isEmpty()) {
            return;
        }

        log.debug("Quartz processando {} e-mail(s) pendente(s)", pendentes.size());

        for (EmailOutbox email : pendentes) {
            EmailOutbox emailRetorno = this.emailServices.enviarEmail(email);
            this.emailOutboxServices.salvarEmail(emailRetorno);
        }
    }
}
