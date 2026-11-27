package com.hsrg.mqtt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * MQTT 连接/重连/订阅诊断日志开关。
 * <p>
 * 通过 {@code mqtt.diagnostics.enabled=true|false} 控制（默认 false）。
 * 只在状态变化或低频失败时输出，避免刷屏。
 */
public final class MqttDiagnostics {

  private static final Logger log = LoggerFactory.getLogger("spring.mqtt.diagnostics");
  private static final AtomicBoolean ENABLED = new AtomicBoolean(false);
  /** 同类失败日志最小间隔（毫秒），避免重连失败时刷屏 */
  private static final long FAIL_LOG_INTERVAL_MS = 60_000L;
  private static final Map<String, Long> LAST_FAIL_LOG_AT = new ConcurrentHashMap<>();

  private MqttDiagnostics() {
  }

  public static void setEnabled(boolean enabled) {
    boolean prev = ENABLED.getAndSet(enabled);
    if (prev != enabled) {
      log.info("[mqtt-diag] diagnostics {}", enabled ? "ENABLED" : "DISABLED");
    }
  }

  public static boolean isEnabled() {
    return ENABLED.get();
  }

  public static void info(String format, Object... args) {
    if (isEnabled()) {
      log.info("[mqtt-diag] " + format, args);
    }
  }

  public static void warn(String format, Object... args) {
    if (isEnabled()) {
      log.warn("[mqtt-diag] " + format, args);
    }
  }

  public static void error(String format, Throwable t, Object... args) {
    if (isEnabled()) {
      log.error("[mqtt-diag] " + format, append(args, t));
    }
  }

  public static void error(String format, Object... args) {
    if (isEnabled()) {
      log.error("[mqtt-diag] " + format, args);
    }
  }

  /**
   * 失败类日志：同一 key 至少间隔 {@link #FAIL_LOG_INTERVAL_MS} 才再打一次。
   */
  public static void warnRare(String key, String format, Object... args) {
    if (!isEnabled()) {
      return;
    }
    long now = System.currentTimeMillis();
    Long prev = LAST_FAIL_LOG_AT.get(key);
    if (prev != null && now - prev < FAIL_LOG_INTERVAL_MS) {
      return;
    }
    LAST_FAIL_LOG_AT.put(key, now);
    log.warn("[mqtt-diag] " + format, args);
  }

  public static void errorRare(String key, String format, Throwable t, Object... args) {
    if (!isEnabled()) {
      return;
    }
    long now = System.currentTimeMillis();
    Long prev = LAST_FAIL_LOG_AT.get(key);
    if (prev != null && now - prev < FAIL_LOG_INTERVAL_MS) {
      return;
    }
    LAST_FAIL_LOG_AT.put(key, now);
    log.error("[mqtt-diag] " + format, append(args, t));
  }

  private static Object[] append(Object[] args, Throwable t) {
    if (args == null || args.length == 0) {
      return new Object[]{t};
    }
    Object[] out = new Object[args.length + 1];
    System.arraycopy(args, 0, out, 0, args.length);
    out[args.length] = t;
    return out;
  }
}
