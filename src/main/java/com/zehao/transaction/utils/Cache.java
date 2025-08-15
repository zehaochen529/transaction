package com.zehao.transaction.utils;

import java.util.function.Supplier;

public interface Cache<K, V> {
    V get(K key, Supplier<V> loader);
    void put(K key, V value);
    void invalidate(K key);
    void invalidateAll();
    long size();
}