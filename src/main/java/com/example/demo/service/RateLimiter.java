package com.example.demo.service;

import java.util.concurrent.ConcurrentHashMap;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class RateLimiter {

	private record Counter(int count, long expiresAt) {}

	private final ConcurrentHashMap<String,Counter> counters = new ConcurrentHashMap<>();
	
	public boolean tryAcquire(String key, int limit, long windowMillis) {
		long now = System.currentTimeMillis();
		
		Counter counter = counters.compute(key, (k,old)->
			old == null || old.expiresAt() <= now
				?new Counter(1, now+windowMillis)
				:new Counter(Math.min(old.count() +1, limit +1), old.expiresAt()));
		
		
		return counter.count() <= limit;
		
		
	}
	
	public void reset(String key) {
		counters.remove(key);
	}
	
	@Scheduled(fixedDelay = 60_000)
	public void removeExpired() {
		long now = System.currentTimeMillis();
		counters.values().removeIf(counter -> counter.expiresAt() <= now);
		
	}
	
}
