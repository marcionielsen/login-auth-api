package com.nielsen.login_auth_api.repository;

import com.nielsen.login_auth_api.model.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {

    Optional<Usuario> findByEmail(String email);

}
