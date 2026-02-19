package com.example.demo.strategy;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class RoundRobinStrategy implements LoadBalancingStrategy {

	private static final Logger logger = 
			LoggerFactory.getLogger(RoundRobinStrategy.class);
	private final AtomicInteger position = new AtomicInteger(0);

	@Override
	public String selectServer(List<String> servers) {
		int index = Math.abs(position.getAndIncrement() % servers.size());
		String selectedServer = servers.get(index);
		logger.info("RoundRobin selected server: {}", selectedServer);
		return selectedServer;
	}
}
