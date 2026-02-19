package com.example.demo.service;

import static com.example.demo.constants.HttpStatusConstants.SERVICE_UNAVAILABLE;
import static com.example.demo.constants.ResponseStatus.ERROR;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.demo.constants.HttpStatusConstants;
import com.example.demo.constants.ResponseStatus;
import com.example.demo.dto.ResponseDTO;
import com.example.demo.dto.ResponseWrapper;
import com.example.demo.exception.NoHealthyServerException;
import com.example.demo.health.HealthCheckService;
import com.example.demo.strategy.LoadBalancingStrategy;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import reactor.core.publisher.Mono;

@Service
public class LoadBalancerServiceImpl implements LoadBalancerService {

	 private static final Logger logger =
	            LoggerFactory.getLogger(LoadBalancerServiceImpl.class);

	    private final LoadBalancingStrategy strategy;
	    private final HealthCheckService healthCheckService;
	    private final WebClient webClient;

	    public LoadBalancerServiceImpl(LoadBalancingStrategy strategy,
	                               HealthCheckService healthCheckService,
	                               WebClient webClient) {
	        this.strategy = strategy;
	        this.healthCheckService = healthCheckService;
	        this.webClient = webClient;
	    }
	    
	    
	    @CircuitBreaker(name = "backendCB", fallbackMethod = "fallbackResponse")
	    public Mono<ResponseWrapper<String>> forwardRequest(String path, ServerHttpRequest request) {
	    	
	    	if (!path.startsWith("/api/")) 
	            return Mono.error(new IllegalArgumentException("Invalid path"));
	        
	    	
	    	Map<String, Boolean> serverStatus = healthCheckService.getServerStatus();
	        List<String> healthyServers = serverStatus.entrySet().stream()
	                .filter(Map.Entry::getValue)
	                .map(Map.Entry::getKey)
	                .collect(Collectors.toList());
	        
	        if (healthyServers.isEmpty()) {
	        	logger.error("No healthy servers available!");
	        	return Mono.error(new NoHealthyServerException("No healthy servers available"));
	        }

	        String server = strategy.selectServer(healthyServers);
	        logger.info("Forwarding request to server {}", server);
	        
	        String authHeader = request.getHeaders().getFirst("Authorization");
	        if (authHeader == null) authHeader = "";

	        return webClient.mutate().baseUrl(server).build()
	                .get()
	                .uri(path)
	                .header("Authorization", authHeader)
	                .retrieve()
	                .bodyToMono(String.class)
	                .timeout(Duration.ofSeconds(3))
	                .map(resp -> new ResponseWrapper<>(new ResponseDTO<>(ResponseStatus.SUCCESS, resp), HttpStatusConstants.SUCCESS))
	                .onErrorResume(ex -> Mono.just(new ResponseWrapper<>(
	                        new ResponseDTO<>(ERROR, "Backend server error"),
	                        SERVICE_UNAVAILABLE
	                )));
	    }
	    
	    private Mono<ResponseWrapper<String>> fallbackResponse(String path, Throwable ex) {
	    	logger.error("Circuit breaker triggered for path {}: {}", path, ex.getMessage());
	        return Mono.just(new ResponseWrapper<>(
	                new ResponseDTO<>(ERROR, "Server unavailable (circuit breaker)"),
	                SERVICE_UNAVAILABLE
	        ));
	    }
}
