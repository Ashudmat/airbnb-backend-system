package com.codingshuttle.airbnb_clone.dtos;

import lombok.Data;

@Data
public class SignUpRequestDto {
    String email;
    String name;
    String password;
}
