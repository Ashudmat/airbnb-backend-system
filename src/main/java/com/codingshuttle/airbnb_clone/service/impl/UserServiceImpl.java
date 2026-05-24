package com.codingshuttle.airbnb_clone.service.impl;

import com.codingshuttle.airbnb_clone.dtos.BookingDtoResponse;
import com.codingshuttle.airbnb_clone.dtos.UserProfileUpdateDto;
import com.codingshuttle.airbnb_clone.entities.Booking;
import com.codingshuttle.airbnb_clone.entities.User;
import com.codingshuttle.airbnb_clone.exceptions.ResourceNotFoundException;
import com.codingshuttle.airbnb_clone.repository.BookingRepository;
import com.codingshuttle.airbnb_clone.repository.UserRepository;
import com.codingshuttle.airbnb_clone.service.UserService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.codingshuttle.airbnb_clone.util.AppUtils.getCurrentUser;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final ModelMapper modelMapper;
    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("User not found with ID: " + id));
    }

    @Override
    public void updateProfile(UserProfileUpdateDto userProfileUpdateDto) {
        User user = getCurrentUser();

        if(userProfileUpdateDto.getDateOfBirth() != null) {user.setDateOfBirth(userProfileUpdateDto.getDateOfBirth());}
        if(userProfileUpdateDto.getName() != null) {user.setName(userProfileUpdateDto.getName());}
        if (userProfileUpdateDto.getGender() != null) {user.setGender(userProfileUpdateDto.getGender());}

        userRepository.save(user);
    }

    @Override
    public List<BookingDtoResponse> getMyBookings() {
        User user = getCurrentUser();

        return bookingRepository.findByUser(user).stream()
                .map(booking -> modelMapper.map(booking, BookingDtoResponse.class))
                .toList();

    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found with email: " + email));
    }
}
