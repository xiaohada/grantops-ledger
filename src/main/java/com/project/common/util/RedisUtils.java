package com.project.common.util;

import org.springframework.stereotype.Component;

/**
 * Scaffold stub: no Redis required. BaseSpringController.getUserInfo() returns null.
 * Replace with a real Redis-backed session store when integrating auth.
 */
@Component
public class RedisUtils {
    public static String SESSION_USER_KEY = "currentuser";

    public String getSESSION_USER_KEY() {
        return SESSION_USER_KEY;
    }

    public <K, HK, HV> HV hashGet(K key, String item) {
        return null;
    }
}
