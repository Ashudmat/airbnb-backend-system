package com.codingshuttle.airbnb_clone.service.impl;

import com.codingshuttle.airbnb_clone.entities.Booking;
import com.codingshuttle.airbnb_clone.entities.User;
import com.codingshuttle.airbnb_clone.repository.BookingRepository;
import com.codingshuttle.airbnb_clone.service.CheckoutService;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.checkout.Session;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CheckoutServiceImpl implements CheckoutService {

    //Here in short, we have to create sessions and for that pass the session create params
    //From this session, we'll get the sessionId and sessionUrl
    //We have to store the sessionId with our booking and return the sessionUrl back to the client


    private final BookingRepository bookingRepository;
    @Override
    public String getCheckoutSession(Booking booking, String successUrl, String failureUrl) throws StripeException {

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        CustomerCreateParams customerCreateParams = CustomerCreateParams.builder()
                .setEmail(user.getEmail())
                .setName(user.getName())
                .build();

        Customer customer = Customer.create(customerCreateParams);

        SessionCreateParams sessionCreateParams = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setBillingAddressCollection(SessionCreateParams.BillingAddressCollection.REQUIRED)
                .setCustomer(customer.getId())
                .setSuccessUrl(successUrl)
                .setCancelUrl(failureUrl)
                .addLineItem(
                    SessionCreateParams.LineItem.builder()
                            .setQuantity(1L)
                            .setPriceData(
                                    SessionCreateParams.LineItem.PriceData.builder()
                                            .setCurrency("inr")
                                            .setUnitAmount(booking.getAmount().multiply(BigDecimal.valueOf(100)).longValue())
                                            .setProductData(
                                                    SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                            .setName(booking.getHotel().getName() + " " + booking.getRoom().getType())
                                                            .setDescription("Hotel ID: " + booking.getId())
                                                            .build()
                                            )
                                            .build()
                            )
                            .build()
                )
                .build();

        Session session = Session.create(sessionCreateParams);

        booking.setPaymentSessionId(session.getId());
        bookingRepository.save(booking);
        return session.getUrl();

    }
}
