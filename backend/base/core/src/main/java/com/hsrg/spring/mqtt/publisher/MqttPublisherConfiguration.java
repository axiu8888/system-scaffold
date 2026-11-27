package com.hsrg.spring.mqtt.publisher;

import com.hsrg.spring.mqtt.CommonsMqttConfiguration;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * MQTT
 */
@Configuration
public class MqttPublisherConfiguration extends CommonsMqttConfiguration {

  /**
   * 客户端ID前缀
   */
  @Value("#{@environment['spring.mqtt.publisher.client-id-prefix'] ?: 'mqtt-publisher-'}")
  private String clientIdPrefix;

  /**
   * 发布的客户端数量
   */
  @Value("#{@environment['spring.mqtt.publisher.client-count'] ?: 1}")
  private int clientCount;
  /**
   * 发布的客户端地址
   */
  @Value("#{@environment['spring.mqtt.publisher.serverURIs'] ?: null}")
  private String serverURIs;

  /**
   * 消息发布的客户端
   */
  @Primary
  @ConditionalOnMissingBean(name = "mqttPublisher")
  @Bean("mqttPublisher")
  public MqttPublisher mqttPublisher(MqttConnectOptions options) {
    String[] publisherServerURIs = StringUtils.isBlank(serverURIs) ? options.getServerURIs() : serverURIs.split(",");
    return new MqttPublisher(publisherServerURIs, options, clientIdPrefix, clientCount);
  }

}
