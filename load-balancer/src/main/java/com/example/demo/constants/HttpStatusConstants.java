package com.example.demo.constants;

import org.springframework.http.HttpStatus;

public final class HttpStatusConstants {

	public static final HttpStatus SUCCESS = HttpStatus.OK;
    public static final HttpStatus BAD_REQUEST = HttpStatus.BAD_REQUEST;
    public static final HttpStatus SERVICE_UNAVAILABLE = HttpStatus.SERVICE_UNAVAILABLE;

    private HttpStatusConstants() {}
}
