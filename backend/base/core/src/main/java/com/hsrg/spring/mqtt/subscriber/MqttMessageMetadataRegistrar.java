package com.hsrg.spring.mqtt.subscriber;

import com.hsrg.core.EventLoop;
import com.hsrg.core.IdUtils;
import com.hsrg.core.ShutdownHook;
import com.hsrg.core.executable.SimpleMethodInvoker;
import com.hsrg.mqtt.MqttCallbackDispatcher;
import com.hsrg.mqtt.PahoMqttClient;
import com.hsrg.spring.BeanHelper;
import com.hsrg.spring.annotation.AnnotationBeanProcessor;
import com.hsrg.spring.annotation.AnnotationMetadata;
import com.hsrg.spring.annotation.AnnotationResolverImpl;
import com.hsrg.spring.annotation.MetadataHandler;
import com.hsrg.spring.ctx.SpringCtxHolder;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.paho.client.mqttv3.IMqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.integration.mqtt.support.MqttMessageConverter;
import org.springframework.messaging.Message;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * MQTT注册器
 */
public class MqttMessageMetadataRegistrar extends AnnotationBeanProcessor implements MetadataHandler {

  static final Logger log = LoggerFactory.getLogger(MqttMessageMetadataRegistrar.class);

  /**
   * 代理
   */
  private MqttConnectOptions options;
  /**
   * 默认的订阅客户端
   */
  private IMqttClient client;
  /**
   * 消息分发器
   */
  private MqttCallbackDispatcher dispatcher;

  private MqttMessageConverter messageConverter = new DefaultPahoMessageConverter();

  public MqttMessageMetadataRegistrar(MqttConnectOptions options) {
    this.options = options;
    this.setMetadataHandler(this);
    this.setResolver(new AnnotationResolverImpl(MqttMessageListener.class));
  }

  @Override
  public void handle(List<AnnotationMetadata> metadatas) {
    for (AnnotationMetadata metadata : metadatas) {
      MqttMessageListener listener = metadata.getFirstAnnotation(MqttMessageListener.class);
      if (listener.singleClient() || StringUtils.isNotBlank(listener.serverURI())) {
        // 单独的客户端
        String id = IdUtils.nextLowerLetterId(listener.clientIdPrefix(), null, 16);
        MqttConnectOptions opts = BeanHelper.copy(getOptions());
        if (StringUtils.isNotBlank(listener.serverURI())) {
          String serverURI;
          try {
            new URI(listener.serverURI());
            serverURI = listener.serverURI();
          } catch (Exception e) {
            serverURI = SpringCtxHolder.getEnvProperty(listener.serverURI());
            if (StringUtils.isBlank(serverURI)) {
              throw new IllegalArgumentException("MQTT地址错误: " + listener.serverURI());
            }
          }
          opts.setServerURIs(new String[]{serverURI});
        }
        PahoMqttClient client = new PahoMqttClient(opts, id);
        client.setExecutor(EventLoop.newSingle(false));
        // 自动重连
        client.setAutoReconnect(true);
        // 重新连接的间隔
        client.setDelay(5000);
        // 消息分发器，自动重连等
        MqttCallbackDispatcher dispatcher = new MqttCallbackDispatcher();
        client.setCallback(dispatcher);
        // 订阅
        subscribe(metadata, client, dispatcher, listener);
      } else {
        subscribe(metadata, getClient(), getDispatcher(), listener);
      }
    }
  }

  protected void subscribe(AnnotationMetadata metadata,
                           IMqttClient client,
                           MqttCallbackDispatcher dispatcher,
                           MqttMessageListener listener) {
    final SimpleMethodInvoker invoker = new SimpleMethodInvoker(metadata.getBean(), metadata.getMethod());
    List<String> topics = Stream.of(listener.topics())
        .filter(StringUtils::isNotBlank)
        .map(String::trim)
        .map(key -> StringUtils.getIfBlank(SpringCtxHolder.getEnvProperty(key), () -> key))
        .collect(Collectors.toList());
    EventLoop.asyncIO(() -> {
      dispatcher.subscribe(topics, (topic, msg) -> {
        if (listener.async()) {
          EventLoop.asyncIO(() -> {
            Message<?> message = getMessageConverter().toMessage(topic, msg);
            try {
              invoker.invoke(topic, msg.getPayload(), msg, message, message.getHeaders());
            } catch (Exception e) {
              log.error("throws: " + e.getMessage(), e);
            }
          });
        } else {
          Message<?> message = getMessageConverter().toMessage(topic, msg);
          try {
            invoker.invoke(topic, msg.getPayload(), msg, message, message.getHeaders());
          } catch (Exception e) {
            log.error("throws: " + e.getMessage(), e);
          }
        }
      });
    }, Math.max(listener.startupDelay(), 0));
    try {
      if (!client.isConnected()) {
        // 连接客户端
        client.connect();
      }
    } catch (MqttException ignore) {/*^_^*/}

    // 进程结束时关闭客户端
    ShutdownHook.register(() -> {
      try {
        if (client.isConnected()) {
          client.disconnectForcibly();
        }
      } catch (Exception e) {/*^_^*/}
    });
  }


  public MqttConnectOptions getOptions() {
    return options;
  }

  public void setOptions(MqttConnectOptions options) {
    this.options = options;
  }

  public MqttMessageConverter getMessageConverter() {
    return messageConverter;
  }

  public void setMessageConverter(MqttMessageConverter messageConverter) {
    this.messageConverter = messageConverter;
  }

  public IMqttClient getClient() {
    return client;
  }

  public void setClient(IMqttClient client) {
    this.client = client;
  }

  public MqttCallbackDispatcher getDispatcher() {
    return dispatcher;
  }

  public void setDispatcher(MqttCallbackDispatcher dispatcher) {
    this.dispatcher = dispatcher;
  }
}
