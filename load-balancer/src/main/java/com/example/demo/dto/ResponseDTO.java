package com.example.demo.dto;

public class ResponseDTO<T> {

	private String status; // "success" or "error"
	private T data; // actual response data

	public ResponseDTO() {
	}

	public ResponseDTO(String status, T data) {
		this.status = status;
		this.data = data;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}
}
