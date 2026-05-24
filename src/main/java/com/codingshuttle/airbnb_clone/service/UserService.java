package com.codingshuttle.airbnb_clone.service;

import com.codingshuttle.airbnb_clone.dtos.BookingDtoResponse;
import com.codingshuttle.airbnb_clone.dtos.UserProfileUpdateDto;
import com.codingshuttle.airbnb_clone.entities.User;

import java.util.List;

public interface UserService {

    User getUserById(Long id);

    void updateProfile(UserProfileUpdateDto userDto);

    List<BookingDtoResponse> getMyBookings();
}
