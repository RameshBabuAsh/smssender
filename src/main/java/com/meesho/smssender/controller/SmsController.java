package com.meesho.smssender.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.meesho.smssender.dto.SmsRequest;
import com.meesho.smssender.dto.SmsResponse;
import com.meesho.smssender.service.SmsService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1/sms")
public class SmsController {

    private final SmsService smsService;

    public SmsController(SmsService smsService) {
        this.smsService = smsService;
    }
    
    @PostMapping("/send")
    public ResponseEntity<SmsResponse> sendSms(@Valid @RequestBody SmsRequest request) {
        smsService.processSms(request.getMobileNumber(), request.getMessage());
        return ResponseEntity.accepted().body(new SmsResponse("ENQUEUED", "Message enqueued for delivery"));
    }
}