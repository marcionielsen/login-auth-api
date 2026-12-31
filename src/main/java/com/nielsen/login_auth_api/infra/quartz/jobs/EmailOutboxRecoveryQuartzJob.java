package com.nielsen.login_auth_api.infra.quartz.jobs;

import com.nielsen.login_auth_api.model.enums.EmailStatus;
import com.nielsen.login_auth_api.repository.EmailOutboxRepository;
import com.nielsen.login_auth_api.services.EmailOutboxServices;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Component
@DisallowConcurrentExecution
public class EmailOutboxRecoveryQuartzJob implements Job {

    private final EmailOutboxServices emailOutboxServices;

    // Tempo máximo que um e-mail pode ficar em PROCESSING antes de ser considerado travado
    @Value("${app.email.outbox.processing-timeout-minutes:6}")
    private long processingTimeoutMinutes;

    public EmailOutboxRecoveryQuartzJob(EmailOutboxServices emailOutboxServices) {
        this.emailOutboxServices = emailOutboxServices;
    }

    @Override
    public void execute(JobExecutionContext context) {
        Instant agora = Instant.now();
        Instant limiteTempo = agora.minus(Duration.ofMinutes(processingTimeoutMinutes));

        int recuperados = this.emailOutboxServices.recuperarEmailsPresos(
                EmailStatus.PROCESSING, // status atual dos registros travados
                EmailStatus.PENDING,    // volta para a fila se ainda houver tentativas
                EmailStatus.FAILED,     // move para quarentena se atingir maxTentativas (poison pill)
                limiteTempo,            // ex.: agora menos 6 minutos
                agora                   // nova proximaTentativa para os que voltarem para PENDING
        );

        if (recuperados > 0) {
            log.warn("Quartz recuperou {} e-mail(s) preso(s) em PROCESSING há mais de {} min.",
                    recuperados, processingTimeoutMinutes);
        }
    }
}