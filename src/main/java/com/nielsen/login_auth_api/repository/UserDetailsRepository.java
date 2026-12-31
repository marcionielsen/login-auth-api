package com.nielsen.login_auth_api.repository;

import com.nielsen.login_auth_api.model.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

public interface UserDetailsRepository extends JpaRepository<Usuario, String> {

    UserDetails findByEmail(String email);
}
