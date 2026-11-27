package com.hsrg.scaffold.common.utils;

import java.util.UUID;

public final class IdUtils {

    private IdUtils() {
    }

    /**
     * Generate a 32-character UUID string without dashes.
     */
    public static String simpleUuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
