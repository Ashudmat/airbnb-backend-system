package com.codingshuttle.airbnb_clone.dtos;

import com.codingshuttle.airbnb_clone.enums.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SignUpRequestDto {
    String email;
    String name;
    String password;
    Gender gender;
    @JsonFormat(pattern = "dd-MM-yyyy")
    LocalDate dateOfBirth;
}
