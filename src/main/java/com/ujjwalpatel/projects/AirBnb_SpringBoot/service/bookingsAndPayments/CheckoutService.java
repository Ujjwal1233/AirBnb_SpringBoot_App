package com.ujjwalpatel.projects.AirBnb_SpringBoot.service.bookingsAndPayments;

import com.ujjwalpatel.projects.AirBnb_SpringBoot.entity.Bookings.Booking;

public interface CheckoutService {
    String getCheckoutSession(Booking booking, String successUrl, String failureUrl);
}
