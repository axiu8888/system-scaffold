package com.hsrg.spring.mqtt;

import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MQTT服务配置
 */
@EnableConfigurationProperties
@Configuration
public class CommonsMqttConfiguration {

  /**
   * MQTT配置
   */
  @ConditionalOnMissingBean
  @Bean
  public MqttProperty mqttProperty() {
    return new MqttProperty();
  }

  /**
   * MQTT连接器选项
   */
  @ConditionalOnMissingBean
  @Bean
  public MqttConnectOptions mqttConnectOptions(MqttProperty property) {
    return property.toMqttConnectOptions();
  }

}
