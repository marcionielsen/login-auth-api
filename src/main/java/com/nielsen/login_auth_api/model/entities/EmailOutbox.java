package com.nielsen.login_auth_api.model.entities;

import com.nielsen.login_auth_api.model.enums.EmailStatus;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "email_outbox",
        indexes = {
                @Index(name = "idx_email_outbox_status_proxima", columnList = "status, proxima_tentativa")
        }
)
public class EmailOutbox implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String destinatario;

    @Column(nullable = false)
    private String assunto;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String corpoHtml;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EmailStatus status = EmailStatus.PENDING;

    @Column(nullable = false)
    private int tentativas = 0;

    @Column(nullable = false)
    private int maxTentativas = 5;

    @Column(name = "proxima_tentativa", nullable = false)
    private Instant proximaTentativa = Instant.now();

    @Column(name = "ultimo_erro", length = 500)
    private String ultimoErro;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm = Instant.now();

    @Column(name = "enviado_em")
    private Instant enviadoEm;

    @Column(name = "bloqueado_em")
    private Instant bloqueadoEm;

    protected EmailOutbox() {}

    public EmailOutbox(String destinatario, String assunto, String corpoHtml, int maxTentativas) {
        this.destinatario = destinatario;
        this.assunto = assunto;
        this.corpoHtml = corpoHtml;
        this.maxTentativas = maxTentativas;
        this.status = EmailStatus.PENDING;
        this.proximaTentativa = Instant.now();
        this.criadoEm = Instant.now();
    }

    public void marcarComoProcessando() {
        this.status = EmailStatus.PROCESSING;
        this.bloqueadoEm = Instant.now();
    }

    public void marcarComoEnviado() {
        this.status = EmailStatus.SENT;
        this.enviadoEm = Instant.now();
        this.bloqueadoEm = null;
        this.ultimoErro = null;
    }

    public void registrarFalha(String erro) {
        this.bloqueadoEm = null;
        this.tentativas++;
        this.ultimoErro = (erro != null && erro.length() > 500) ? erro.substring(0, 500) : erro;

        if (this.tentativas >= this.maxTentativas) {
            this.status = EmailStatus.FAILED;
        } else {
            this.status = EmailStatus.PENDING;
            // Backoff exponencial: 2^tentativas * 30s (ex: 60s, 120s, 240s, 480s)
            long delaySegundos = (long) Math.pow(2, this.tentativas) * 30L;
            this.proximaTentativa = Instant.now().plusSeconds(delaySegundos);
        }
    }

    // Getters
    public UUID getId() { return id; }
    public String getDestinatario() { return destinatario; }
    public String getAssunto() { return assunto; }
    public String getCorpoHtml() { return corpoHtml; }
    public EmailStatus getStatus() { return status; }
    public int getTentativas() { return tentativas; }
    public int getMaxTentativas() { return maxTentativas; }
    public Instant getProximaTentativa() { return proximaTentativa; }
}