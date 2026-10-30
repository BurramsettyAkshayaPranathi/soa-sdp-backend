
package com.klef.soa.sdp.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse
{
    private Long id;
    private String name;
    private String email;
    private String contact;
    private String role;
    private String department;
}
