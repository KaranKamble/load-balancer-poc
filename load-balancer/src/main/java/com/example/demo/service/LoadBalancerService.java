package com.example.demo.service;

import org.springframework.http.server.reactive.ServerHttpRequest;
import com.example.demo.dto.ResponseWrapper;
import reactor.core.publisher.Mono;

public interface LoadBalancerService {

	Mono<ResponseWrapper<String>> forwardRequest(String path, ServerHttpRequest request);
}
