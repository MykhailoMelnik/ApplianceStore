package com.appliancestore.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginDTO {
    @NotBlank(message = "{validation.username.notblank}")
    private String username;
    
    @NotBlank(message = "{validation.password.notblank}")
    private String password;
}


