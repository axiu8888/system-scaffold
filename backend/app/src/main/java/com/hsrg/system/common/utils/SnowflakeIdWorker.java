package com.hsrg.system.common.utils;

/**
 * 雪花算法 ID 生成器（Twitter Snowflake）。
 * 64 位 long = 符号位(1) + 时间戳(41) + 机器ID(10) + 序列号(12)。
 * 线程安全，单机部署用 JVM 内自增 workerId（可通过 system property 覆盖）。
 */
public final class SnowflakeIdWorker {

    private final long workerId;
    private final long datacenterId;
    private long sequence = 0L;
    private long lastTimestamp = -1L;

    private static final long WORKER_ID_BITS = 5L;
    private static final long DATACENTER_ID_BITS = 5L;
    private static final long SEQUENCE_BITS = 12L;
    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);
    private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_ID_BITS);
    private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);
    private static final long WORKER_SHIFT = SEQUENCE_BITS;
    private static final long DATACENTER_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATACENTER_ID_BITS;
    /** 起始时间戳：2020-01-01 00:00:00 */
    private static final long START_TIME = 1577836800000L;

    private static final SnowflakeIdWorker INSTANCE = createDefault();

    private SnowflakeIdWorker(long workerId, long datacenterId) {
        if (workerId < 0 || workerId > MAX_WORKER_ID) throw new IllegalArgumentException("workerId 超出范围");
        if (datacenterId < 0 || datacenterId > MAX_DATACENTER_ID) throw new IllegalArgumentException("datacenterId 超出范围");
        this.workerId = workerId;
        this.datacenterId = datacenterId;
    }

    private static SnowflakeIdWorker createDefault() {
        int w = parseInt(System.getProperty("logic.snowflake.workerId"), 0);
        int d = parseInt(System.getProperty("logic.snowflake.datacenterId"), 0);
        return new SnowflakeIdWorker(w, d);
    }

    private static int parseInt(String v, int def) {
        try { return v == null ? def : Integer.parseInt(v); } catch (NumberFormatException e) { return def; }
    }

    public static long nextId() {
        return INSTANCE.next();
    }

    private synchronized long next() {
        long timestamp = System.currentTimeMillis();
        if (timestamp < lastTimestamp) {
            // 系统时钟回拨：直接等待到上次的毫秒，避免产生重复 ID
            timestamp = lastTimestamp;
        }
        if (timestamp == lastTimestamp) {
            sequence = (sequence + 1) & SEQUENCE_MASK;
            if (sequence == 0) {
                // 当前毫秒序列号用尽，自旋到下一毫秒
                while (timestamp <= lastTimestamp) timestamp = System.currentTimeMillis();
            }
        } else {
            sequence = 0L;
        }
        lastTimestamp = timestamp;
        return ((timestamp - START_TIME) << TIMESTAMP_SHIFT)
                | (datacenterId << DATACENTER_SHIFT)
                | (workerId << WORKER_SHIFT)
                | sequence;
    }
}
