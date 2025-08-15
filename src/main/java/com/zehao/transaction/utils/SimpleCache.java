package com.zehao.transaction.utils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/*
* 缓存工具类，暂时不用，读多写少的场景可以加上
* */
public class SimpleCache<K, V> implements Cache<K, V> {
    private static class CacheEntry<V> {
        private final V value;
        private final long expireTime;

        CacheEntry(V value, long ttlMillis) {
            this.value = value;
            this.expireTime = System.currentTimeMillis() + ttlMillis;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }
    }

    private final Map<K, CacheEntry<V>> cacheMap = new ConcurrentHashMap<>();
    private final long defaultTtlMillis;
    private final int maxSize;

    public SimpleCache(long defaultTtl, TimeUnit timeUnit, int maxSize) {
        this.defaultTtlMillis = timeUnit.toMillis(defaultTtl);
        this.maxSize = maxSize;
    }

    @Override
    public V get(K key, Supplier<V> loader) {
        CacheEntry<V> entry = cacheMap.get(key);

        if (entry != null && !entry.isExpired()) {
            return entry.value;
        }

        V value = loader.get();
        put(key, value);
        return value;
    }

    @Override
    public void put(K key, V value) {
        if (cacheMap.size() >= maxSize) {
            cleanExpiredEntries();

            if (cacheMap.size() >= maxSize) {
                removeOldestEntry();
            }
        }

        cacheMap.put(key, new CacheEntry<>(value, defaultTtlMillis));
    }

    @Override
    public void invalidate(K key) {
        cacheMap.remove(key);
    }

    @Override
    public void invalidateAll() {
        cacheMap.clear();
    }

    @Override
    public long size() {
        return cacheMap.size();
    }

    private void cleanExpiredEntries() {
        cacheMap.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }

    private void removeOldestEntry() {
        cacheMap.keySet().stream().findFirst().ifPresent(cacheMap::remove);
    }
}