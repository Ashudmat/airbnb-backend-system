package com.codingshuttle.airbnb_clone.dtos;

import com.codingshuttle.airbnb_clone.enums.Gender;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UserProfileUpdateDto {
    private LocalDate dateOfBirth;
    private Gender gender;
    private String name;
}
