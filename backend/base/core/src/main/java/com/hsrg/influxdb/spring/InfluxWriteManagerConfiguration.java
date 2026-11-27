package com.hsrg.influxdb.spring;

import com.hsrg.core.IOUtils;
import com.hsrg.core.IdUtils;
import com.hsrg.influxdb.template.InfluxTemplate;
import com.hsrg.influxdb.write.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

/**
 * influxdb 写入管理配置
 */
@Lazy
@EnableInfluxDB
@Configuration
public class InfluxWriteManagerConfiguration {

  /**
   * 配置属性
   */
  @ConditionalOnMissingBean(InfluxWriteOptions.class)
  @Bean
  public InfluxWriteOptions influxWriteOptions() {
    return new InfluxWriteOptions();
  }

  /**
   * 行协议文件工厂
   */
  @ConditionalOnMissingBean
  @Bean
  public LineFileFactory lineFileFactory(InfluxWriteOptions writeOptions) {
    return dir -> IOUtils.createFile(dir, IdUtils.uuid() + writeOptions.getSuffix());
  }

  /**
   * 行协议文件工厂
   */
  @ConditionalOnMissingBean
  @Bean
  public LineFileListener lineFileListener(InfluxTemplate template) {
    return new SimpleLineFileListener(template);
  }

  /**
   * 保存InfluxDB数据的管理实例
   *
   * @param template     ...
   * @param writeOptions 配置属性
   * @return 写入管理类实例
   */
  @ConditionalOnMissingBean
  @Bean
  public InfluxWriteManager influxWriteManager(InfluxWriteOptions writeOptions,
                                               InfluxTemplate template,
                                               LineFileFactory lineFileFactory,
                                               LineFileListener lineFileListener) {
    if (StringUtils.isBlank(writeOptions.getCacheDir())) {
      throw new IllegalArgumentException("请配置缓存行协议文件的目录，前缀[com.hsrg.influxdb.write]");
    }
    InfluxWriteManager manager;
    if (writeOptions.isShardingEnable()) {
      manager = new ShardingInfluxWriteManager(template.getOptions(), writeOptions);
    } else {
      manager = new InfluxWriteManagerImpl(writeOptions);
    }
    manager.setTemplate(template);
    manager.setLineFileFactory(lineFileFactory);
    manager.setLineFileListener(lineFileListener);
    return manager;
  }

  /**
   * 程序启动时自动写入的监听
   *
   * @param writeManager 写入管理
   * @return 监听实例
   */
  @ConditionalOnMissingBean(AutoWriteListener.class)
  @Bean
  public AutoWriteListener influxAutoWriteListener(InfluxWriteManager writeManager) {
    return new AutoWriteListener(writeManager);
  }


}
