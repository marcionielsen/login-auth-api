package com.nielsen.login_auth_api.infra.quartz.config;

import com.nielsen.login_auth_api.infra.quartz.jobs.EmailOutboxRecoveryQuartzJob;
import com.nielsen.login_auth_api.infra.quartz.jobs.EnviarEmailJob;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.quartz.SimpleScheduleBuilder.simpleSchedule;

@Configuration
public class QuartzConfiguration {

    @Value("${app.email.outbox.interval-minutes:3}")
    private int intervalMinutes;

    @Value("${app.email.outbox.repeat-count:5}")
    private int repeatCount;

    @Bean
    public JobDetail getJobDetail() {
        return JobBuilder.newJob()
                .ofType(EnviarEmailJob.class)
                .withDescription("Job responsavel por enviar emails")
                .withIdentity("ENVIAR_EMAIL_JOB", "EMAIL-GROUP")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger getTrigger(@Qualifier("getJobDetail") JobDetail jobDetail) {

        return TriggerBuilder.newTrigger()
                .forJob(jobDetail)
                .withIdentity("ENVIAR_EMAIL_TRIGGER", "EMAIL-GROUP")
                .withSchedule(simpleSchedule()
                        .withIntervalInMinutes(intervalMinutes)
                        .withRepeatCount(repeatCount)
                        // Se o servidor ficou ocupado e perdeu disparos, executa o próximo sem acumular atrasados
                        .withMisfireHandlingInstructionNextWithRemainingCount() )
                .build();
    }

    @Bean
    public JobDetail emailOutboxRecoveryJobDetail() {
        return JobBuilder.newJob(EmailOutboxRecoveryQuartzJob.class)
                .withDescription("Job responsavel por enviar emails para recuperação de senha")
                .withIdentity("EMAIL_OUTBOX_RECOVERY_JOB", "EMAIL-GROUP")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger emailOutboxRecoveryTrigger(
            @Qualifier("emailOutboxRecoveryJobDetail") JobDetail emailOutboxRecoveryJobDetail,
            @Value("${app.email.outbox.recovery-interval-minutes:5}") int recoveryIntervalMinutes) {
        return TriggerBuilder.newTrigger()
                .forJob(emailOutboxRecoveryJobDetail)
                .withIdentity("EMAIL_OUTBOX_RECOVERY_TRIGGER", "EMAIL-GROUP")
                .withSchedule(
                        SimpleScheduleBuilder.simpleSchedule()
                                .withIntervalInMinutes(recoveryIntervalMinutes)
                                .repeatForever()
                                .withMisfireHandlingInstructionNextWithRemainingCount()
                )
                .build();
    }
}
