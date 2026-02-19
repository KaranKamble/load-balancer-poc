package com.example.demo.exception;

public class NoHealthyServerException extends RuntimeException {
	
    public NoHealthyServerException(String message) {
        super(message);
    }
}
