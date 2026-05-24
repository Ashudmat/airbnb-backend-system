package com.codingshuttle.airbnb_clone.repository;

import com.codingshuttle.airbnb_clone.entities.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuestRepository extends JpaRepository<Guest, Long> {
}


