package com.codingshuttle.airbnb_clone.dtos;


import com.codingshuttle.airbnb_clone.enums.Gender;
import lombok.Data;

@Data
public class GuestDto {

    private String name;

    private Integer age;

    private Gender gender;
}
