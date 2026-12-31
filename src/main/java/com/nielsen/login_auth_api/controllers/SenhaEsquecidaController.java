package com.nielsen.login_auth_api.controllers;


import com.nielsen.login_auth_api.model.dtos.*;
import com.nielsen.login_auth_api.services.RecuperarSenhaServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth/forgotPassword")
public class SenhaEsquecidaController {

    private static final String SENHA_ALTERADA_COM_SUCESSO = "Senha alterada com sucesso!";
    private static final String CODIGO_OTP_OU_EMAIL_INVALIDO = "Código OTP ou email inválido!";
    private static final String CODIGO_OTP_EXPIROU = "Código OTP expirou!";
    private static final String DADOS_DA_REQUISICAO_ESTAO_INCORRETOS = "Dados da requisição estão incorretos!";
    private static final String EMAIL_PARA_VALIDACAO_ENVIADO =
            "Email para validação enviado! Verifique sua caixa principal ou de Spam!";
    private static final String EMAIL_INVALIDO_USUARIO_NAO_ENCONTRADO =
            "Email inválido, usuário não encontrado! Por favor, informe um outro email válido!";
    private static final String NOVA_SENHA_E_SENHA_CONFIRMACAO_DIFERENTES =
            "Nova senha e senha de confirmação são diferentes ou estão inválidas! Por favor, informe novas senhas!";

    @Autowired
    private RecuperarSenhaServices recuperarSenhaServices;

    @PostMapping("/recuperarSenha")
    public ResponseEntity<String> recuperarSenha(@RequestBody RecuperarSenhaRequestDTO recuperarSenhaRequestDTO) {

        UsuarioDTO usuarioDTO = this.recuperarSenhaServices.verificarEmail(recuperarSenhaRequestDTO.email());

        if (usuarioDTO == null) {
            return ResponseEntity.badRequest().body(EMAIL_INVALIDO_USUARIO_NAO_ENCONTRADO);
        }

        return ResponseEntity.ok(EMAIL_PARA_VALIDACAO_ENVIADO);
    }

    @PostMapping("/verifyOTP")
    public ResponseEntity<String> verificarOtp(@RequestBody VerificarOtpRequestDTO verificarOtpRequestDTO) {

        VerificarOtpResponseDTO responseDTO = this.recuperarSenhaServices
                .validarOtp(Long.parseUnsignedLong(verificarOtpRequestDTO.otp()), verificarOtpRequestDTO.email());

        if (responseDTO == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(EMAIL_INVALIDO_USUARIO_NAO_ENCONTRADO);
        }

        return switch (responseDTO.message()) {
            case CODIGO_OTP_OU_EMAIL_INVALIDO ->
                    ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDTO.message());
            case CODIGO_OTP_EXPIROU -> ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(responseDTO.message());
            default -> ResponseEntity.status(HttpStatus.OK).body(responseDTO.message());
        };

    }

    @PostMapping("/alterarSenha")
    public ResponseEntity<String> alterarSenha(@RequestBody AlterarSenhaRequestDTO alterarSenhaRequestDTO) {

        if (alterarSenhaRequestDTO != null) {

            AlterarSenhaResponseDTO alterarSenhaResponseDTO = this.recuperarSenhaServices.alterarSenha(alterarSenhaRequestDTO);

            return switch (alterarSenhaResponseDTO.message()) {
                case SENHA_ALTERADA_COM_SUCESSO ->
                     ResponseEntity.status(HttpStatus.OK).body(alterarSenhaResponseDTO.message());
                case EMAIL_INVALIDO_USUARIO_NAO_ENCONTRADO ->
                     ResponseEntity.status(HttpStatus.NOT_FOUND).body(alterarSenhaResponseDTO.message());
                case NOVA_SENHA_E_SENHA_CONFIRMACAO_DIFERENTES ->
                     ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(alterarSenhaResponseDTO.message());
                default ->throw new IllegalStateException("Unexpected value: " + alterarSenhaResponseDTO.message());
            };
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(DADOS_DA_REQUISICAO_ESTAO_INCORRETOS);
    }

}
