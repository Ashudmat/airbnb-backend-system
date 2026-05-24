package com.codingshuttle.airbnb_clone.service;

import com.codingshuttle.airbnb_clone.entities.Booking;
import com.stripe.exception.StripeException;


public interface CheckoutService {
    String getCheckoutSession(Booking booking, String successUrl, String failureUrl) throws StripeException;
}
