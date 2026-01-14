package com.meesho.smssender.exception;

public class BlockedNumberException extends RuntimeException {
    public BlockedNumberException(String message) {
        super(message);
    }
}
