package com.mimhus.shared_kernel.port;

import java.time.Duration;
import java.util.Optional;

public interface CachePort {
    <T> void put (String key, T value, Duration ttl);
    <T> Optional<T> get (String key, Class<T> type);
    void evict (String key);
    void clear ();
}
