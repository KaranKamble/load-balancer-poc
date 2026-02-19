package com.example.demo.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import io.netty.channel.ChannelOption;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

@Configuration
public class AppConfig {

	@Bean
	public WebClient webClient() {
		
		ConnectionProvider provider = ConnectionProvider.builder("fixed")
		        .maxConnections(100) 
		        .pendingAcquireTimeout(Duration.ofSeconds(10))
		        .build();

		HttpClient httpClient = HttpClient.create(provider)
		        .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 2000)
		        .responseTimeout(Duration.ofSeconds(2))
		        .keepAlive(true)
		        .compress(true);

	    return WebClient.builder()
	            .clientConnector(new ReactorClientHttpConnector(httpClient))
	            .build();
	}
	
}
