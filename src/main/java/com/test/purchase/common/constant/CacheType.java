package com.test.purchase.common.constant;

import lombok.Getter;

@Getter
public enum CacheType {
    KEY_CACHE("KeyCache", 1000, 600);

    CacheType(String cacheName, int maximumSize, int expireAfterWriteOfSeconds) {
        this.cacheName = cacheName;
        this.maximumSize = maximumSize;
        this.expireAfterWriteOfSeconds = expireAfterWriteOfSeconds;
    }

    /**
     *  cacheName : 캐시 이름
     *  maximumSize : 캐시 최대 사이즈
     *  expireAfterWriteOfSeconds : 캐시 만료 시간(TTL)
     */
    private String cacheName;
    private int maximumSize;
    private int expireAfterWriteOfSeconds;
}