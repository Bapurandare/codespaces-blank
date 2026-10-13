package com.example.seathold.controller;

import com.example.seathold.dto.CreateHoldRequestDto;
import com.example.seathold.dto.CreateHoldResponseDto;
import com.example.seathold.service.HoldService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/holds")
public class HoldController {
    private final HoldService holdService;

    public HoldController(HoldService holdService) {
        this.holdService = holdService;
    }

    @PostMapping
    public ResponseEntity<CreateHoldResponseDto> createHold(@RequestBody CreateHoldRequestDto request) {
        CreateHoldResponseDto response = holdService.createHold(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
