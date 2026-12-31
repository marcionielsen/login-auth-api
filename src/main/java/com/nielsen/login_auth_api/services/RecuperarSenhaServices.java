package com.nielsen.login_auth_api.services;

import com.nielsen.login_auth_api.model.dtos.*;
import com.nielsen.login_auth_api.model.entities.SenhaEsquecida;
import com.nielsen.login_auth_api.model.entities.Usuario;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

@Slf4j
@Service
public class RecuperarSenhaServices {

    @Autowired
    private UsuarioServices usuarioServices;

    @Autowired
    private SenhaEsquecidaServices senhaEsquecidaServices;

    @Autowired
    private EmailServices emailServices;

    @Autowired
    private EmailOutboxServices emailOutboxServices;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UsuarioDTO verificarEmail(String email) {

        UsuarioDTO usuario = usuarioServices.findByEmail(email);

        if (usuario != null) {
            enviarEmailOtp(usuario.email());
        }

        return usuario;
    }

    public void enviarEmailOtp(String email) {

        long otp = otpGerador();

        Usuario usuario = this.usuarioServices.findUsuarioByEmail(email);

//        MailBody mailBody = MailBody.builder()
//                .addressTo(email)
//                .subject("Redefinição da sua senha")
//                .textMessage("Este é o seu código validação para a redefinição da sua senha: " + otp)
//                .build();

        // 2. Grava na tabela email_outbox na MESMA transação (sem I/O de rede!)
        String html = "<p>Este é o seu código validação para a redefinição da sua senha: <b>" + otp + "</b></p>";
        this.emailOutboxServices.enfileirar(email, "Recuperação de Senha", html);

//        SenhaEsquecida senhaEsquecida = SenhaEsquecida.builder()
//                .otp(otp)
//                .usuario(usuario)
//                .expirationTime(LocalDateTime.now().plusSeconds(70))
//                .build();

//        this.senhaEsquecidaServices.salvar(senhaEsquecida);

        // Criar JOB com re-tentativas de envio, caso o serviço de e-mail esteja com problemas para enviar e-mails.
//        this.emailServices.sendSimpleMessage(mailBody);

    }

    public VerificarOtpResponseDTO validarOtp(Long otp, String email) {
        Usuario usuario = this.usuarioServices.findUsuarioByEmail(email);

        if (usuario != null) {
            SenhaEsquecida senhaEsquecida = this.senhaEsquecidaServices.findByOtpAndUsuario(otp, usuario);

            if (senhaEsquecida == null) {
                return VerificarOtpResponseDTO.builder()
                        .email(null)
                        .otp(null)
                        .message("Código OTP ou email inválido!")
                        .build();
            }

            DateTimeFormatter frmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            Instant instant = Instant.now();

            boolean isBefore = senhaEsquecida.getExpirationTime().isBefore(LocalDateTime.from(instant));

            log.info("##>> Expiration Time: {}", senhaEsquecida.getExpirationTime().format(frmt));
            log.info("##>> Instant Now()..: {}", LocalDateTime.from(instant).format(frmt));
            log.info("##>> isBefore ......: {}", isBefore);

            if (isBefore) {
                this.senhaEsquecidaServices.deletarSenhaEsquecida(senhaEsquecida);

                return VerificarOtpResponseDTO.builder()
                        .email(null)
                        .otp(null)
                        .message("Código OTP expirou!")
                        .build();
            }

            return VerificarOtpResponseDTO.builder()
                    .email(senhaEsquecida.getUsuario().getEmail())
                    .otp(senhaEsquecida.getOtp().toString())
                    .message("Código OTP válido!")
                    .build();
        }

        return null;
    }

    @Transactional
    public AlterarSenhaResponseDTO alterarSenha(AlterarSenhaRequestDTO alterarSenhaRequestDTO) {

        AlterarSenhaResponseDTO alterarSenhaResponseDTO;

        if (! this.isSenhaConfirmada(alterarSenhaRequestDTO) ) {
            alterarSenhaResponseDTO = AlterarSenhaResponseDTO.builder()
                    .email(alterarSenhaRequestDTO.email())
                    .message("Nova senha e senha de confirmação são diferentes ou estão inválidas! Por favor, informe novas senhas!")
                    .build();

            return alterarSenhaResponseDTO;
        }

        Usuario usuario = this.usuarioServices.findUsuarioByEmail(alterarSenhaRequestDTO.email());

        if (usuario != null) {

            if (alterarSenhaRequestDTO.otp() != null) {
                long otp = alterarSenhaRequestDTO.otp();

                SenhaEsquecida senhaEsquecida = this.senhaEsquecidaServices.findByOtpAndUsuario(otp, usuario);
                if (senhaEsquecida != null) {
                    this.senhaEsquecidaServices.deletarSenhaEsquecida(senhaEsquecida);
                }
            }

            LocalDateTime dataAlteracao = LocalDateTime.now();
            usuario.setDataUltimaAtualizacao(dataAlteracao);
            usuario.setPassword(this.passwordEncoder.encode(alterarSenhaRequestDTO.senhaNova()));

            UsuarioDTO usuarioDTO = this.usuarioServices.salvarUsuario(usuario);

            alterarSenhaResponseDTO = AlterarSenhaResponseDTO.builder()
                    .email(usuarioDTO.email())
                    .message("Senha alterada com sucesso!")
                    .build();

            return alterarSenhaResponseDTO;
        }

        alterarSenhaResponseDTO = AlterarSenhaResponseDTO.builder()
                .email(alterarSenhaRequestDTO.email())
                .message("Email inválido, usuário não encontrado! Por favor, informe um outro email válido!")
                .build();

        return alterarSenhaResponseDTO;
    }

    public boolean isSenhaConfirmada(AlterarSenhaRequestDTO alterarSenhaRequestDTO) {

        return isSenhaConfirmada(alterarSenhaRequestDTO.email(), alterarSenhaRequestDTO.otp(),
                alterarSenhaRequestDTO.senhaNova(), alterarSenhaRequestDTO.senhaNovaConfirmada());
    }

    public boolean isSenhaConfirmada(String email, String senhaNova, String senhaNovaConfirmada) {

        log.info("Senha nova: {}", senhaNova);
        log.info("Senha nova confirmada: {}", senhaNovaConfirmada);
        log.info("Senha confirmada: {}", senhaNovaConfirmada.equals(senhaNova) ? "Ok" : "Não");

        if (email.isBlank() || senhaNova.isBlank() ||  senhaNovaConfirmada.isBlank()) {
            return false;
        }

        return senhaNovaConfirmada.equals(senhaNova);
    }

    public boolean isSenhaConfirmada(String email, Long otp, String senhaNova,  String senhaNovaConfirmada) {
        log.info("OTP: {}", otp.toString());

        return isSenhaConfirmada(email, senhaNova, senhaNovaConfirmada);
    }

    private long otpGerador() {
        Random random = new Random();

        return  random.nextLong(100_000L, 999_999L);
    }
}
