package com.codingshuttle.airbnb_clone.dtos;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class InventoryDto {
    private Long id;
    private LocalDate date;
    private Integer totalCount;
    private Integer bookedCount;
    private Integer reservedCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private BigDecimal surgeFactor;
    private Boolean closed;

}
