package com.nielsen.login_auth_api.repository;

import com.nielsen.login_auth_api.model.entities.SenhaEsquecida;
import com.nielsen.login_auth_api.model.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SenhaEsquecidaRepository extends JpaRepository<SenhaEsquecida, Long> {

    Optional<SenhaEsquecida> findByOtpAndUsuario(Long otp, Usuario usuario);
}
