package com.nielsen.login_auth_api.model.entities;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "grupos_usuarios")
public class GruposUsuarios implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "grupo_usuario_seq_gen")
    @SequenceGenerator(
            name = "usuario_seq_gen",
            sequenceName = "seq_usuario_id", // Nome exato no PostgreSQL
            allocationSize = 50              // Deve ser igual ao INCREMENT no banco!
    )
    private long id;

    private String descricao;

    @CreatedDate
    private LocalDateTime dataCadastro ;

}
