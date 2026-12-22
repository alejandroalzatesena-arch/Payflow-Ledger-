package com.payflow.ledger.backendcore.domain.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {
    private Long id;
    private String username;
    private String password;
    private String rol;
    private Boolean enabled;
}
