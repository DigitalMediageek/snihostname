package com.example.snihostname.tls;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.apache.commons.codec.binary.Hex;

import java.util.concurrent.TimeUnit;

public class SniSessionCache {

    private static SniSessionCache instance = new SniSessionCache();

    public static SniSessionCache get() {
        return instance;
    }

    private final Cache<String, String> sniHostNameCache = Caffeine.newBuilder()
            .maximumSize(50000)
            .expireAfterWrite(24, TimeUnit.HOURS)
            .build();

    public void putHostname(String sessionId, String sniHostName) {
        sniHostNameCache.put(sessionId, sniHostName);
    }

    public void putHostname(byte[] sessionId, String sniHostName) {
        putHostname(Hex.encodeHexString(sessionId), sniHostName);
    }

    public String getHostname(String sessionId) {
        return sniHostNameCache.getIfPresent(sessionId);
    }
}
