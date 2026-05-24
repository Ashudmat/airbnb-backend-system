package com.codingshuttle.airbnb_clone.controller;

import com.codingshuttle.airbnb_clone.dtos.InventoryDto;
import com.codingshuttle.airbnb_clone.dtos.UpdateInventoryRequestDto;
import com.codingshuttle.airbnb_clone.service.InventoryService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/rooms/{roomId}")
    public ResponseEntity<List<InventoryDto>> getAllInventoryByRoom(@PathVariable Long roomId){
        return ResponseEntity.ok(inventoryService.getAllInventoryByRoom(roomId));
    }

    @PostMapping("/rooms/{roomId}")
    public ResponseEntity<Void> updateInventoryByRoom(@PathVariable Long roomId,
                                                      @RequestBody UpdateInventoryRequestDto requestDto){
        inventoryService.updateInventoryByRoom(roomId,requestDto);
        return ResponseEntity.noContent().build();
    }

}
