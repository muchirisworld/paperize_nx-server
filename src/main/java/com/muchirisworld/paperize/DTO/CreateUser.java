package com.muchirisworld.paperize.DTO;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUser {

    private String firstName;
    private String surname;
    private String email;
    private String password;

}
