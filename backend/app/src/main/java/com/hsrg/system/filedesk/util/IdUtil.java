package com.hsrg.system.filedesk.util;

import com.hsrg.core.DateFmtter;

import java.util.UUID;

/**
 * ID 生成工具：基于 UUID 生成无横线随机 ID。
 */
public final class IdUtil {

    private IdUtil() {}

    public static String uuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static String now() {
        return DateFmtter.fmtNow("yyyy-MM-dd HH:mm:ss");
    }
}
