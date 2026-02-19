package com.example.demo.strategy;
import java.util.List;

public interface LoadBalancingStrategy {

	String selectServer(List<String> servers);
}
