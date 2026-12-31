package com.nielsen.login_auth_api.model.entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
@Entity
public class SenhaEsquecida implements Serializable {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long otp;

    @Column(nullable = false)
    private LocalDateTime expirationTime;

    @OneToOne
    private Usuario usuario;

}
