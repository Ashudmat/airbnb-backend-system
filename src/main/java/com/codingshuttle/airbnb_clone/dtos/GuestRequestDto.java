package com.codingshuttle.airbnb_clone.dtos;
import lombok.Data;

import java.util.Set;
@Data
public class GuestRequestDto {

    private Set<GuestDto> guests;
}
