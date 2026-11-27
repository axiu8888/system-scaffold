package com.hsrg.influxdb.spring;

import com.hsrg.influxdb.InfluxApiFactory;
import com.hsrg.influxdb.InfluxOptions;
import com.hsrg.influxdb.convert.LineProtocolConverterFactory;
import com.hsrg.influxdb.convert.PointConverterFactory;
import com.hsrg.influxdb.template.InfluxTemplate;
import com.hsrg.influxdb.template.InfluxTemplateImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * InfluxTemplate
 */
@Slf4j
@EnableConfigurationProperties
@Configuration
public class InfluxConfiguration {

  /**
   * 属性配置
   */
  @ConfigurationProperties("com.hsrg.influxdb")
  @ConditionalOnMissingBean
  @Bean
  public InfluxOptions influxDBOptions() {
    return new InfluxOptions();
  }

  /**
   * Point转换工厂
   */
  @ConditionalOnMissingBean
  @Bean
  public PointConverterFactory pointConverterFactory() {
    return PointConverterFactory.get();
  }

  /**
   * 行协议转换工厂
   */
  @ConditionalOnMissingBean
  @Bean
  public LineProtocolConverterFactory lineProtocolConverterFactory() {
    return LineProtocolConverterFactory.get();
  }


  /**
   * Api工厂
   */
  @ConditionalOnMissingBean
  @Bean
  public InfluxApiFactory influxApiFactory() {
    return InfluxApiFactory.newInstance();
  }


  /**
   * InfluxTemplate
   *
   * @param options          配置
   * @param converterFactory point 转换工厂
   * @return 返回 RxJavaInfluxDBTemplate
   */
  @ConditionalOnMissingBean
  @Bean
  public InfluxTemplate influxTemplate(InfluxOptions options,
                                       InfluxApiFactory factory,
                                       PointConverterFactory converterFactory) {
    InfluxTemplate template = InfluxTemplateImpl.create(options, factory, converterFactory);
    try {
      template.createDatabase(template.getDatabase());
    } catch (Exception e) {
      log.error("throw: " + e.getMessage(), e);
    }
    return template;
  }

}
