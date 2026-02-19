package com.example.demo.health;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import jakarta.annotation.PostConstruct;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;
import static com.example.demo.constants.HealthStatus.*;


@Service
public class HealthCheckService {

	private final WebClient webClient;
	private final Map<String, Boolean> serverStatus = new ConcurrentHashMap<>();
	private static final Logger logger =
            LoggerFactory.getLogger(HealthCheckService.class);
	
	@Value("${servers}")
    private String servers;

	public HealthCheckService(WebClient webClient) {
		this.webClient = webClient;
	}

	@PostConstruct
    public void init() {
        for (String server : servers.split(",")) {
            serverStatus.put(server.trim(), false);
        }
        logger.info("Initialized servers dynamically: {}", serverStatus.keySet());
    }
	
	public Map<String, Boolean> getServerStatus() {
		return serverStatus;
	}

	@Scheduled(fixedDelayString = "${health.check.delay:50000}", initialDelay = 5000)
    public void checkHealth() {

        logger.info("Starting health check cycle...");

        Flux.fromIterable(serverStatus.keySet())
                .flatMap(this::checkSingleServer, 5) // limit concurrency
                .doOnComplete(() -> logger.info("Health check cycle completed."))
                .doOnError(error -> logger.error("Unexpected stream error", error))
                .blockLast(); // block until the health check finishes
    }
	
	
	private Mono<Void> checkSingleServer(String server) {

        return webClient.mutate().baseUrl(server).build()
                .get()
                .uri("/api/health")
                .retrieve()     
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(2))
                .retryWhen(
                        Retry.backoff(2, Duration.ofMillis(300))
                                .filter(this::isRetryableError)
                )
                .map(response -> UP.equalsIgnoreCase(response.trim()))
                .doOnNext(isUp -> {
                    serverStatus.put(server, isUp);

                    if (isUp) {
                        logger.info("Server {} is UP", server);
                    } else {
                        logger.warn("Server {} responded but not healthy", server);
                    }
                })
                .onErrorResume(ex -> {
                    serverStatus.put(server, false);
                    logger.error("Server {} is DOWN: {}", server, ex.getMessage());
                    return Mono.empty();
                })
                .then();
    }

    private boolean isRetryableError(Throwable throwable) {
        return throwable instanceof WebClientRequestException
                || throwable instanceof TimeoutException;
    }
}
