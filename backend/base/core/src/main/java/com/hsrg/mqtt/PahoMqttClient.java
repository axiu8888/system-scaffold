package com.hsrg.mqtt;

import com.hsrg.core.EventLoop;
import com.hsrg.core.IdUtils;
import com.hsrg.core.TimeUtils;
import com.hsrg.core.functions.IConsumer;
import com.hsrg.core.functions.IFunction;
import jakarta.annotation.Nullable;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 简单的MQTT客户端
 */
public class PahoMqttClient implements IPahoMqttClient {

  /**
   * 创建MQTT客户端
   *
   * @param options  配置可选项
   * @param clientId 客户端ID
   * @return 返回MQTT客户端对象
   */
  public static IMqttClient provide(MqttConnectOptions options, String clientId) {
    return provide(options, clientId, new MemoryPersistence());
  }

  /**
   * 创建MQTT客户端
   *
   * @param options  配置可选项
   * @param clientId 客户端ID
   * @return 返回MQTT客户端对象
   */
  public static IMqttClient provide(MqttConnectOptions options, String clientId, MqttClientPersistence persistence) {
    try {
      clientId = clientId != null ? clientId : IdUtils.uuid();
      return new MqttClient(options.getServerURIs()[0], clientId, persistence);
    } catch (MqttException e) {
      throw new MqttPahoClientException(e);
    }
  }

  private final MqttCallbackListener listener = new MqttCallbackListener();
  /**
   * 客户端
   */
  private IMqttClient raw;
  /**
   * 参数
   */
  private MqttConnectOptions options;
  /**
   * 连接数次统计
   */
  private final AtomicInteger connectCounter = new AtomicInteger(0);
  /**
   * 是否自动重连
   */
  private boolean autoReconnect = false;
  /**
   * 是否已经断开
   */
  private boolean disconnected = false;
  /**
   * 自动连接的间隔，默认1000毫秒
   */
  private long delay = 1000;
  /**
   * 最新一次尝试连接的时间
   */
  private long lastReconnectTime = 0;
  /**
   * 是否正在连接中（防止 reconnect/connect 叠打触发 32110）
   */
  private final AtomicBoolean connecting = new AtomicBoolean(false);
  /**
   * 回调
   */
  private IMqttCallback callback = new MqttCallbackDelegate(null);
  /**
   * 调度器
   */
  private ScheduledExecutorService executor;

  public PahoMqttClient(String clientId) {
    this(new MqttConnectOptions(), clientId);
  }

  public PahoMqttClient(MqttConnectOptions options, String clientId) {
    this(provide(options, clientId), options);
  }

  public PahoMqttClient(IMqttClient source) {
    this(source, null);
  }

  public PahoMqttClient(IMqttClient source, MqttConnectOptions options) {
    this.raw = source;
    this.options = options;
    this.options.setMaxInflight(1000);//默认为10，设备并发大是会报错，改成1000  2022-10-18
    source.setCallback(listener);
  }

  /**
   * 尝试连接
   *
   * @param raw     客户端
   * @param options 连接参数
   */
  protected boolean tryConnect(IMqttClient raw, MqttConnectOptions options) {
    String clientId = safeClientId(raw);
    try {
      if (raw.isConnected()) {
        return true;
      }
      if (isDisconnected()) {
        return false;
      }
      synchronized (this) {
        if (raw.isConnected()) {
          return true;
        }
        // 已有连接动作在进行：直接跳过，避免 Paho 32110
        if (!connecting.compareAndSet(false, true)) {
          MqttDiagnostics.warnRare(clientId + ":connecting",
              "clientId={}, skip connect: already connecting", clientId);
          return false;
        }
        try {
          this.setDisconnected(false);
          boolean reconnect = connectCounter.get() > 0;
          doConnect(raw, options);
          if (raw.isConnected()) {
            int times = connectCounter.getAndIncrement();
            MqttDiagnostics.info("clientId={}, {} success, connectTimes={}",
                clientId, reconnect || times > 0 ? "reconnect" : "connect", times + 1);
            listener.onConnected(times > 0);
            return true;
          }
          MqttDiagnostics.warnRare(clientId + ":connect-false",
              "clientId={}, connect finished but isConnected=false", clientId);
        } finally {
          connecting.set(false);
        }
      }
    } catch (MqttException e) {
      // 32110/已连接：不算致命，留给下次周期重试；切勿再触发 connectionLost 叠加重连任务
      if (isBenignConnectException(e)) {
        MqttDiagnostics.warnRare(clientId + ":32110",
            "clientId={}, benign connect exception code={}, msg={}",
            clientId, e.getReasonCode(), e.getMessage());
        return raw.isConnected();
      }
      // 半开状态清理，避免后续一直 Connect already in progress
      MqttDiagnostics.errorRare(clientId + ":connect-fail",
          "clientId={}, connect failed code={}, msg={}", e,
          clientId, e.getReasonCode(), e.getMessage());
      clearHalfOpenConnection(raw);
    } catch (RuntimeException e) {
      // onConnected/subscribe 抛出时可能落到这里：此时 TCP 可能已连上
      MqttDiagnostics.error("clientId={}, connect callback/subscribe error, isConnected={}",
          e, clientId, raw != null && raw.isConnected());
      throw e;
    }
    return false;
  }

  private String safeClientId(IMqttClient raw) {
    try {
      return raw != null ? raw.getClientId() : "unknown";
    } catch (Exception e) {
      return "unknown";
    }
  }

  /**
   * 统一走 {@link IMqttClient#connect}（MqttClient 会等待完成），
   * 不再用异步语义的 {@code reconnect()}，以免未完成又发起下一次连接。
   */
  private void doConnect(IMqttClient raw, MqttConnectOptions options) throws MqttException {
    try {
      if (options != null) {
        options.setConnectionTimeout(Math.min(Math.max(options.getConnectionTimeout(), 1), 3)); // 1~3 秒
        options.setMaxReconnectDelay(Math.min(options.getMaxReconnectDelay(), 120_000));
        if (isAutoReconnect()) {
          options.setAutomaticReconnect(false); // 自研重连，关闭 Paho 内置自动重连
          options.setConnectionTimeout(Math.min(options.getConnectionTimeout(),
              Math.max(1, (int) (getDelay() / 1000))));
        }
        raw.connect(options);
      } else {
        raw.connect();
      }
    } catch (MqttException e) {
      if (e.getReasonCode() == MqttException.REASON_CODE_CLIENT_CONNECTED) {
        return;
      }
      throw e;
    }
  }

  private static boolean isBenignConnectException(MqttException e) {
    int code = e.getReasonCode();
    return code == MqttException.REASON_CODE_CONNECT_IN_PROGRESS
        || code == MqttException.REASON_CODE_CLIENT_CONNECTED;
  }

  private static void clearHalfOpenConnection(IMqttClient raw) {
    try {
      if (raw != null && !raw.isConnected()) {
        raw.disconnectForcibly(0, 0);
      }
    } catch (Exception ignore) { /* ~ */ }
  }

  /**
   * 尝试连接
   *
   * @param raw 客户端
   */
  protected void tryDisconnect(IMqttClient raw) {
    setDisconnected(true);
    connectCounter.set(0);
    connecting.set(false);
    if (raw.isConnected()) {
      try {
        raw.disconnectForcibly();
      } catch (MqttException ignore) { /* ~ */ }
      finally {
        callback.onDisconnected(this, null);
      }
    }
    listener.cancel();
  }

  public boolean isDisconnected() {
    return disconnected;
  }

  public void setDisconnected(boolean disconnected) {
    this.disconnected = disconnected;
  }

  public boolean isAutoReconnect() {
    return autoReconnect;
  }

  public void setAutoReconnect(boolean autoReconnect) {
    this.autoReconnect = autoReconnect;
  }

  protected IMqttClient getClient() {
    return getClient(false);
  }

  protected IMqttClient getClient(boolean autoConnect) {
    IMqttClient c = this.raw;
    if (autoConnect && !isDisconnected() && !c.isConnected()) {
      if (TimeUtils.diffNow(getLastReconnectTime()) > this.delay) {
        try {
          tryConnect(c, options);
          c = this.raw;
        } finally {
          this.setLastReconnectTime(System.currentTimeMillis());
        }
      }
    }
    return c;
  }

  public long getDelay() {
    return delay;
  }

  public void setDelay(long delay) {
    this.delay = delay;
  }

  public long getLastReconnectTime() {
    return lastReconnectTime;
  }

  public void setLastReconnectTime(long lastReconnectTime) {
    this.lastReconnectTime = lastReconnectTime;
  }

  public ScheduledExecutorService getExecutor() {
    return executor;
  }

  public void setExecutor(ScheduledExecutorService executor) {
    this.executor = executor;
  }

  protected <T> T tryCatch(IFunction<IMqttClient, T> func) {
    return tryCatch(func, true);
  }

  protected <T> T tryCatch(IFunction<IMqttClient, T> func, boolean autoReconnect) {
    try {
      return func.apply(getClient(autoReconnect));
    } catch (Exception e) {
      throw new MqttPahoClientException(e);
    }
  }

  protected void tryCatch(IConsumer<IMqttClient> c) {
    tryCatch(c, true);
  }

  protected void tryCatch(IConsumer<IMqttClient> c, boolean autoReconnect) {
    try {
      c.accept(getClient(autoReconnect));
    } catch (Exception e) {
      throw new MqttPahoClientException(e);
    }
  }

  @Override
  public void connect() {
    tryConnect(getClient(false), options);
  }

  @Override
  public void connect(MqttConnectOptions options) {
    this.options = options;
    tryConnect(getClient(false), options);
  }

  @Override
  public IMqttToken connectWithResult(MqttConnectOptions options) {
    throw new MqttPahoClientException("不支持此方法!");
  }

  @Override
  public void disconnect() {
    tryDisconnect(getClient(false));
  }

  @Override
  public void disconnect(long quiesceTimeout) {
    tryDisconnect(getClient(false));
  }

  @Override
  public void disconnectForcibly() {
    tryDisconnect(getClient(false));
  }

  @Override
  public void disconnectForcibly(long disconnectTimeout) {
    tryDisconnect(getClient(false));
  }

  @Override
  public void disconnectForcibly(long quiesceTimeout, long disconnectTimeout) {
    tryDisconnect(getClient(false));
  }

  @Override
  public void subscribe(String topicFilter) {
    tryCatch((IConsumer<IMqttClient>) c -> c.subscribe(topicFilter));
  }

  @Override
  public void subscribe(String[] topicFilters) {
    tryCatch((IConsumer<IMqttClient>) c -> c.subscribe(topicFilters));
  }

  @Override
  public void subscribe(String topicFilter, int qos) {
    tryCatch((IConsumer<IMqttClient>) c -> c.subscribe(topicFilter, qos));
  }

  @Override
  public void subscribe(String[] topicFilters, int[] qos) {
    tryCatch((IConsumer<IMqttClient>) c -> c.subscribe(topicFilters, qos));
  }

  @Override
  public void subscribe(String topicFilter, IMqttMessageListener messageListener) {
    tryCatch((IConsumer<IMqttClient>) c -> c.subscribe(topicFilter, messageListener));
  }

  @Override
  public void subscribe(String[] topicFilters, IMqttMessageListener[] messageListeners) {
    tryCatch((IConsumer<IMqttClient>) c -> c.subscribe(topicFilters, messageListeners));
  }

  @Override
  public void subscribe(String topicFilter, int qos, IMqttMessageListener messageListener) {
    tryCatch((IConsumer<IMqttClient>) c -> c.subscribe(topicFilter, qos, messageListener));
  }

  @Override
  public void subscribe(String[] topicFilters, int[] qos, IMqttMessageListener[] messageListeners) {
    tryCatch((IConsumer<IMqttClient>) c -> c.subscribe(topicFilters, qos, messageListeners));
  }

  @Override
  public IMqttToken subscribeWithResponse(String topicFilter) {
    return tryCatch((IFunction<IMqttClient, IMqttToken>) c -> c.subscribeWithResponse(topicFilter));
  }

  @Override
  public IMqttToken subscribeWithResponse(String topicFilter, IMqttMessageListener messageListener) {
    return tryCatch((IFunction<IMqttClient, IMqttToken>) c -> c.subscribeWithResponse(topicFilter, messageListener));
  }

  @Override
  public IMqttToken subscribeWithResponse(String topicFilter, int qos) {
    return tryCatch((IFunction<IMqttClient, IMqttToken>) c -> c.subscribeWithResponse(topicFilter, qos));
  }

  @Override
  public IMqttToken subscribeWithResponse(String topicFilter, int qos, IMqttMessageListener messageListener) {
    return tryCatch((IFunction<IMqttClient, IMqttToken>) c -> c.subscribeWithResponse(topicFilter, qos, messageListener));
  }

  @Override
  public IMqttToken subscribeWithResponse(String[] topicFilters) {
    return tryCatch((IFunction<IMqttClient, IMqttToken>) c -> c.subscribeWithResponse(topicFilters));
  }

  @Override
  public IMqttToken subscribeWithResponse(String[] topicFilters, IMqttMessageListener[] messageListeners) {
    return tryCatch((IFunction<IMqttClient, IMqttToken>) c -> c.subscribeWithResponse(topicFilters, messageListeners));
  }

  @Override
  public IMqttToken subscribeWithResponse(String[] topicFilters, int[] qos) {
    return tryCatch((IFunction<IMqttClient, IMqttToken>) c -> c.subscribeWithResponse(topicFilters, qos));
  }

  @Override
  public IMqttToken subscribeWithResponse(String[] topicFilters, int[] qos, IMqttMessageListener[] messageListeners) {
    return tryCatch((IFunction<IMqttClient, IMqttToken>) c -> c.subscribeWithResponse(topicFilters, qos, messageListeners));
  }

  @Override
  public void unsubscribe(String topicFilter) {
    tryCatch((IConsumer<IMqttClient>) c -> c.unsubscribe(topicFilter));
  }

  @Override
  public void unsubscribe(String[] topicFilters) {
    tryCatch((IConsumer<IMqttClient>) c -> c.unsubscribe(topicFilters));
  }

  @Override
  public void publish(String topic, byte[] payload, int qos, boolean retained) {
    tryCatch((IConsumer<IMqttClient>) c -> c.publish(topic, payload, qos, retained));
  }

  @Override
  public void publish(String topic, MqttMessage message) {
    tryCatch((IConsumer<IMqttClient>) c -> c.publish(topic, message));
  }

  @Override
  public void setCallback(MqttCallback callback) {
    if (callback instanceof IMqttCallback) {
      this.callback = (IMqttCallback) callback;
    } else {
      this.callback = new MqttCallbackDelegate(callback);
    }
  }

  public IMqttCallback getCallback() {
    return callback;
  }

  @Override
  public MqttTopic getTopic(String topic) {
    return getClient().getTopic(topic);
  }

  @Override
  public boolean isConnected() {
    return getClient().isConnected();
  }

  @Override
  public String getClientId() {
    return getClient().getClientId();
  }

  @Override
  public String getServerURI() {
    return getClient().getServerURI();
  }

  @Override
  public IMqttDeliveryToken[] getPendingDeliveryTokens() {
    return getClient().getPendingDeliveryTokens();
  }

  @Override
  public void setManualAcks(boolean manualAcks) {
    getClient().setManualAcks(manualAcks);
  }

  @Override
  public void reconnect() {
    tryConnect(this.raw, options);
  }

  @Override
  public void messageArrivedComplete(int messageId, int qos) {
    tryCatch((IConsumer<IMqttClient>) c -> c.messageArrivedComplete(messageId, qos));
  }

  @Override
  public void close() {
    tryCatch(IMqttClient::close);
  }


  public class MqttCallbackListener implements MqttCallback, Runnable {
    /**
     * 重新连接的任务
     */
    final AtomicReference<ScheduledFuture<?>> reconnectTask = new AtomicReference<>();

    public void onConnected(boolean reconnect) {
      callback.onConnected(PahoMqttClient.this, reconnect);
    }

    @Override
    public void connectionLost(Throwable cause) {
      String clientId = safeClientId(raw);
      MqttDiagnostics.error("clientId={}, connectionLost, autoReconnect={}, cause={}",
          cause, clientId, isAutoReconnect(), cause != null ? cause.toString() : "null");
      try {
        connecting.set(false);
        if (isAutoReconnect() && !isDisconnected()) {
          cancel();
          // fixedDelay：等上次 tryConnect 结束后再等一个周期，避免 fixedRate 叠打 32110
          long period = Math.max(Math.min(300_000, getDelay()), 1000);
          reconnectTask.set(getExecutor().scheduleWithFixedDelay(
              this, Math.max(getDelay(), 100), period, TimeUnit.MILLISECONDS));
          MqttDiagnostics.info("clientId={}, schedule reconnect, delay={}ms, period={}ms",
              clientId, Math.max(getDelay(), 100), period);
        } else {
          MqttDiagnostics.warn("clientId={}, will NOT auto-reconnect (autoReconnect={}, disconnected={})",
              clientId, isAutoReconnect(), isDisconnected());
        }
      } finally {
        callback.onDisconnected(PahoMqttClient.this, cause);
      }
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
      callback.messageArrived(topic, message);
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
      callback.deliveryComplete(token);
    }

    final AtomicBoolean lock = new AtomicBoolean(false); // 防止出现死锁：定时任务调度，连接超时不合理，可能出现死锁

    @Override
    public void run() {
      if (lock.compareAndSet(false, true)) {
        String clientId = safeClientId(raw);
        try {
            if (isAutoReconnect()) {
              if (getClient(true).isConnected()) {
                // 已连接则停止重连任务；若随后 subscribe 失败，需靠日志排查（否则会静默卡死）
                cancel();
                MqttDiagnostics.info("clientId={}, reconnect tick: already connected, stop reconnect task and resubscribe",
                    clientId);
                callback.onConnected(PahoMqttClient.this, true);
              } else {
                MqttDiagnostics.warnRare(clientId + ":reconnect-pending",
                    "clientId={}, reconnect tick: still disconnected, will retry", clientId);
              }
            } else {
              cancel();
            }
        } catch (Exception e) {
          MqttDiagnostics.error(
              "clientId={}, reconnect tick error (may leave connected-but-unsubscribed), isConnected={}",
              e, clientId, raw != null && raw.isConnected());
        } finally {
          lock.set(false); // 释放
        }
      }
    }

    public void cancel() {
      EventLoop.cancel(reconnectTask.getAndSet(null));
    }
  }


  static class MqttCallbackDelegate implements IMqttCallback {

    private MqttCallback callback;

    public MqttCallbackDelegate(MqttCallback callback) {
      this.callback = callback;
    }

    @Override
    public void connectionLost(Throwable cause) {
      if (callback != null) {
        callback.connectionLost(cause);
      } else {
        if (cause != null) {
          cause.printStackTrace();
        }
      }
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
      if (callback != null) {
        callback.messageArrived(topic, message);
      }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
      if (callback != null) {
        callback.deliveryComplete(token);
      }
    }

    @Override
    public void onConnected(PahoMqttClient client, boolean reconnect) {
    }

    @Override
    public void onDisconnected(PahoMqttClient client, @Nullable Throwable cause) {
      connectionLost(cause);
    }
  }

}
