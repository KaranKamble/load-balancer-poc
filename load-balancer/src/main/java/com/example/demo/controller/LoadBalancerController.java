package com.example.demo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.demo.dto.ResponseDTO;
import com.example.demo.service.LoadBalancerService;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@Validated 
public class LoadBalancerController {

	private static final Logger logger =
            LoggerFactory.getLogger(LoadBalancerController.class);
    private final LoadBalancerService loadBalancerService;

    public LoadBalancerController(LoadBalancerService loadBalancerService) {
        this.loadBalancerService = loadBalancerService;
    }
    
    @GetMapping("/hello")
    public Mono<ResponseEntity<ResponseDTO<String>>> forwardRequest(ServerHttpRequest request) {
        logger.info("Received request at Load Balancer");
        return loadBalancerService.forwardRequest("/api/hello", request)
                .map(wrapper -> ResponseEntity.status(wrapper.getStatus()).body(wrapper.getBody()));
    }
    
   
}
