package com.codingshuttle.airbnb_clone.controller;

import com.codingshuttle.airbnb_clone.dtos.BookingDtoResponse;
import com.codingshuttle.airbnb_clone.dtos.UserProfileUpdateDto;
import com.codingshuttle.airbnb_clone.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/profile")
    public ResponseEntity<String> updateProfile(@RequestBody UserProfileUpdateDto userProfileUpdateDto) {
        userService.updateProfile(userProfileUpdateDto);
        return ResponseEntity.ok("User updated successfully");
    }

    @GetMapping("/mybookings")
    public ResponseEntity<List<BookingDtoResponse>> getMyBookings() {
        return ResponseEntity.ok(userService.getMyBookings());
    }

}
