package com.codingshuttle.airbnb_clone.entities;

import com.codingshuttle.airbnb_clone.enums.Gender;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Entity
@Setter
@Getter
public class Guest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    private Integer age;

    private String name;

    @Enumerated(EnumType.STRING)
    private Gender gender;

}
