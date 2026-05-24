package com.codingshuttle.airbnb_clone.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelReportDto {
    Long bookingCount;
    BigDecimal totalRevenue;
    BigDecimal averageRevenue;
}
