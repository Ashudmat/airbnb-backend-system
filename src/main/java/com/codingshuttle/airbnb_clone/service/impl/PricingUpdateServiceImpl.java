package com.codingshuttle.airbnb_clone.service.impl;

import com.codingshuttle.airbnb_clone.entities.Hotel;
import com.codingshuttle.airbnb_clone.entities.HotelMinPrice;
import com.codingshuttle.airbnb_clone.entities.Inventory;
import com.codingshuttle.airbnb_clone.repository.HotelMinPriceRepository;
import com.codingshuttle.airbnb_clone.repository.HotelRepository;
import com.codingshuttle.airbnb_clone.repository.InventoryRepository;
import com.codingshuttle.airbnb_clone.strategy.PricingService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PricingUpdateServiceImpl {
    private final HotelMinPriceRepository hotelMinPriceRepository;
    //Scheduler to update the inventory and HotelMinPrice every hour

    private final InventoryRepository inventoryRepository;
    private final HotelRepository hotelRepository;
    private final PricingService pricingService;

    //@Scheduled(cron = "*/10 * * * * *")
    @Scheduled(cron = "0 */5 * * * *")
    public void updatePrice(){
        int page = 0, batchSize = 100;

        while(true){
            Page<Hotel> hotelPage = hotelRepository.findAll(PageRequest.of(page, batchSize));
            if(hotelPage.isEmpty()){
                break;
            }
            hotelPage.getContent().forEach(hotel -> updateHotelPrice(hotel));
            page++;
        }
    }

    public void updateHotelPrice(Hotel hotel) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusYears(1);

        List<Inventory> inventoryList = inventoryRepository.findByHotelAndDateBetween(hotel,startDate,endDate);

        updateInventoryPrice(inventoryList);

        updateHotelMinPrice(hotel,inventoryList,startDate,endDate);
    }

    public void updateInventoryPrice(List<Inventory> inventoryList) {
        for(Inventory inventory : inventoryList){
            BigDecimal dynamicPrice = pricingService.calculateDynamicPrice(inventory);
            inventory.setPrice(dynamicPrice);
        }
        inventoryRepository.saveAll(inventoryList);

    }
    public  void updateHotelMinPrice(Hotel hotel, List<Inventory> inventoryList, LocalDate startDate, LocalDate endDate){
        //compute minimum price per day for hotel
        Map<LocalDate, BigDecimal> dailyMinPrices = inventoryList.stream()
                .collect(Collectors.groupingBy(
                        Inventory::getDate,
                        Collectors.mapping(
                                Inventory::getPrice,
                                Collectors.minBy(Comparator.naturalOrder())
                        )
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().orElse(BigDecimal.ZERO)
                ));
        //prepare HotelPrice entities in bulk
        List<HotelMinPrice> hotelPrices = new ArrayList<>();
        dailyMinPrices.forEach((date, price) -> {

            HotelMinPrice hotelMinPrice =
                    hotelMinPriceRepository.findByHotelAndDate(hotel, date);

            if (hotelMinPrice == null) {
                hotelMinPrice = new HotelMinPrice(hotel, date);
            }

            Integer availableRooms = inventoryList.stream()
                    .filter(inventory -> inventory.getDate().equals(date))
                    .mapToInt(inventory ->
                            inventory.getTotalCount() - inventory.getReservedCount())
                    .sum();

            hotelMinPrice.setAvailableRooms(availableRooms);

            hotelMinPrice.setPrice(price);

            hotelPrices.add(hotelMinPrice);
        });
        hotelMinPriceRepository.saveAll(hotelPrices);
    }



}
