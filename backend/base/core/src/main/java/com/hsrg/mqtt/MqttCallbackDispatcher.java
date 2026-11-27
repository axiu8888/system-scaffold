package com.hsrg.mqtt;

import jakarta.annotation.Nullable;
import org.eclipse.paho.client.mqttv3.MqttMessage;

import java.util.Arrays;
import java.util.List;

/**
 * MQTT消息订阅与分发
 */
public class MqttCallbackDispatcher extends MqttMessageDispatcherImpl<MqttMessage> implements IMqttCallback {

  private PahoMqttClient client;

  public PahoMqttClient getClient() {
    return client;
  }

  @Override
  public void onConnected(PahoMqttClient client, boolean reconnect) {
    this.client = client;
    String clientId = safeClientId(client);
    // 重新订阅
    String[] array = getTopicArray();
    if (array == null || array.length == 0) {
      MqttDiagnostics.warn(
          "clientId={}, onConnected(reconnect={}) but topic list is EMPTY — connected without subscribe",
          clientId, reconnect);
      return;
    }
    try {
      client.subscribe(array);
      MqttDiagnostics.info("clientId={}, onConnected(reconnect={}), subscribed {} topics: {}",
          clientId, reconnect, array.length, summarizeTopics(array));
    } catch (RuntimeException e) {
      MqttDiagnostics.error(
          "clientId={}, onConnected(reconnect={}) subscribe FAILED, topics={}, isConnected={}",
          e, clientId, reconnect, summarizeTopics(array), client != null && client.isConnected());
      throw e;
    }
  }

  @Override
  public void messageArrived(String topic, MqttMessage message) throws Exception {
    handleMessage(topic, message);
  }

  @Override
  public void onDisconnected(PahoMqttClient client, @Nullable Throwable cause) {
    String clientId = safeClientId(client);
    if (MqttDiagnostics.isEnabled()) {
      MqttDiagnostics.warn("clientId={}, onDisconnected, cause={}",
          clientId, cause != null ? cause.toString() : "null");
    } else if (cause != null) {
      cause.printStackTrace();
    }
  }

  @Override
  public void subscribeNotify(TopicSubscription<MqttMessage> subscription,
                              List<String> topics,
                              List<String> uniqueTopics) {
    if (!uniqueTopics.isEmpty()) {
      PahoMqttClient client = getClient();
      if (client != null && client.isConnected()) {
        String[] arr = uniqueTopics.toArray(new String[0]);
        try {
          client.subscribe(arr);
          MqttDiagnostics.info("clientId={}, subscribeNotify uniqueTopics={}",
              safeClientId(client), summarizeTopics(arr));
        } catch (RuntimeException e) {
          MqttDiagnostics.error("clientId={}, subscribeNotify FAILED, topics={}",
              e, safeClientId(client), summarizeTopics(arr));
          throw e;
        }
      } else {
        MqttDiagnostics.warnRare("subscribeNotify:offline",
            "subscribeNotify skipped, client null or offline, topics={}", uniqueTopics);
      }
    }
  }

  @Override
  public void unsubscribeNotify(TopicSubscription<MqttMessage> subscription,
                                List<String> topics,
                                List<String> uniqueTopics) {
    if (!uniqueTopics.isEmpty()) {
      PahoMqttClient client = getClient();
      if (client != null && client.isConnected()) {
        client.unsubscribe(uniqueTopics.toArray(new String[0]));
      }
    }
  }

  private static String safeClientId(PahoMqttClient client) {
    try {
      return client != null ? client.getClientId() : "unknown";
    } catch (Exception e) {
      return "unknown";
    }
  }

  private static String summarizeTopics(String[] topics) {
    if (topics == null) {
      return "null";
    }
    if (topics.length <= 8) {
      return Arrays.toString(topics);
    }
    return Arrays.toString(Arrays.copyOf(topics, 8)) + "...(total=" + topics.length + ")";
  }
}
