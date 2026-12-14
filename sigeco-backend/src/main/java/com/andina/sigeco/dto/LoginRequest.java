package com.andina.sigeco.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String usuario;
    private String password;
}
