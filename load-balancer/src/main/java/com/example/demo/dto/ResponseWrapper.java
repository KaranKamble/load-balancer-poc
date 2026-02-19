package com.example.demo.dto;

import org.springframework.http.HttpStatus;

public class ResponseWrapper<T> {

	private ResponseDTO<T> body;
	private HttpStatus status;

	public ResponseWrapper() {
	}

	public ResponseWrapper(ResponseDTO<T> body, HttpStatus status) {
		this.body = body;
		this.status = status;
	}

	public ResponseDTO<T> getBody() {
		return body;
	}

	public void setBody(ResponseDTO<T> body) {
		this.body = body;
	}

	public HttpStatus getStatus() {
		return status;
	}

	public void setStatus(HttpStatus status) {
		this.status = status;
	}

}
