package com.nielsen.login_auth_api.services;

import com.nielsen.login_auth_api.model.entities.SenhaEsquecida;
import com.nielsen.login_auth_api.model.entities.Usuario;
import com.nielsen.login_auth_api.repository.SenhaEsquecidaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SenhaEsquecidaServices {

    @Autowired
    private SenhaEsquecidaRepository senhaEsquecidaRepository;

    public SenhaEsquecida salvar(SenhaEsquecida senhaEsquecida) {

        return this.senhaEsquecidaRepository.save(senhaEsquecida);
    }

    public SenhaEsquecida findByOtpAndUsuario(Long otp, Usuario usuario) {
        SenhaEsquecida senhaEsquecida = this.senhaEsquecidaRepository.findByOtpAndUsuario(otp, usuario)
                .orElse(null);

        return senhaEsquecida;
    }

    public void deletarSenhaEsquecida(SenhaEsquecida senhaEsquecida){
        this.senhaEsquecidaRepository.delete(senhaEsquecida);
    }
}
