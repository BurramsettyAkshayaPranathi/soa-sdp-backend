
package com.klef.soa.sdp.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.AssertTrue;
import lombok.Data;

@Data
public class UserRequest 
{
    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Invalid Email")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    @Pattern(
        regexp = "^[6-9]\\d{9}$",
        message = "Invalid Contact Number"
    )
    private String contact;

    @NotBlank(message = "Role is required")
    @Pattern(
        regexp = "CUSTOMER|STAFF|ADMIN",
        message = "Role must be one of CUSTOMER, STAFF, ADMIN"
    )
    @Schema(
        description = "User role",
        allowableValues = {"CUSTOMER", "STAFF", "ADMIN"}
      
    )
    private String role;

    private String department;

  
}
