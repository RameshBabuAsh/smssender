package com.meesho.smssender.service;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.meesho.smssender.dto.SmsRequest;
import com.meesho.smssender.exception.BlockedNumberException;
import com.meesho.smssender.repository.BlockedNumberRepository;

@Service
public class SmsService {

    private static final Logger log = LoggerFactory.getLogger(SmsService.class);
    private static final String TOPIC = "sms-requests";

    private final BlockedNumberRepository blockedNumberRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public SmsService(BlockedNumberRepository blockedNumberRepository,
                      KafkaTemplate<String, String> kafkaTemplate,
                      ObjectMapper objectMapper) {
        this.blockedNumberRepository = blockedNumberRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void processSms(String mobileNumber, String message) {
        // Validate input
        if (mobileNumber == null || mobileNumber.isBlank()) {
            throw new IllegalArgumentException("Mobile number cannot be null or empty");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message cannot be null or empty");
        }

        // 1. Check blockList
        if (blockedNumberRepository.isBlocked(mobileNumber)) {
            log.info("blocked number");
            throw new BlockedNumberException("Mobile number is blocked");
        }

        // 2. Build DTO to publish
        SmsRequest kafkaPayload = new SmsRequest(mobileNumber, message);

        // 3. Serialize to JSON
        final String json;
        try {
            json = objectMapper.writeValueAsString(kafkaPayload);
        } catch (JsonProcessingException e) {
            // serialization should not fail normally; if it does, surface an error
            log.error("Failed to serialize SmsRequest", e);
            throw new RuntimeException("Failed to serialize message");
        }

        // 4. Send to Kafka (async) with callback
        CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(TOPIC, mobileNumber, json);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish message to Kafka for [{}]", mobileNumber, ex);
            } else {
                log.info("Published SMS request to Kafka topic={} partition={} offset={}",
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}
