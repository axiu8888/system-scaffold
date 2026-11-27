package com.hsrg.influxdb.write;


import com.hsrg.influxdb.template.InfluxTemplate;
import org.springframework.beans.factory.DisposableBean;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * InfluxDB写入数据的管理类
 */
public interface InfluxWriteManager extends DisposableBean {

  @Override
  default void destroy() throws Exception {
    flushNow();
  }

  /**
   * 缓存目录
   */
  List<File> getCacheDir();

  /**
   * 同步保存
   *
   * @param line 行协议数据
   */
  default void putSync(String line) {
    putSync(Collections.singletonList(line));
  }

  /**
   * 同步保存
   *
   * @param lines 行协议数据
   */
  default void putSync(String... lines) {
    putSync(Arrays.asList(lines));
  }

  /**
   * 同步保存
   *
   * @param lines 行协议数据
   */
  void putSync(List<String> lines);

  /**
   * 异步保存
   *
   * @param line 行协议数据
   */
  default void putAsync(String line) {
    putAsync(Collections.singletonList(line));
  }

  /**
   * 异步保存
   *
   * @param lines 行协议数据
   */
  default void putAsync(String... lines) {
    putAsync(Arrays.asList(lines));
  }

  /**
   * 异步保存
   *
   * @param lines 行协议数据
   */
  void putAsync(List<String> lines);

  /**
   * 立刻保存
   */
  void flushNow();

  /**
   * 检查并上传数据
   */
  void checkFlush();

  /**
   * 写入的数据库
   */
  default String getDatabase() {
    return getTemplate().getDatabase();
  }

  /**
   * 写入的保留策略
   */
  default String getRetentionPolicy() {
    return getTemplate().getRetentionPolicy();
  }

  /**
   * 设置 InfluxWriteOptions
   */
  void setWriteOptions(InfluxWriteOptions writeOptions);

  /**
   * 配置属性
   */
  InfluxWriteOptions getWriteOptions();

  /**
   * 设置 InfluxTemplate
   */
  void setTemplate(InfluxTemplate template);

  /**
   * InfluxDB template
   */
  InfluxTemplate getTemplate();

  /**
   * 设置LineFileFactory
   */
  void setLineFileFactory(LineFileFactory factory);

  /**
   * 获取行协议文件工厂
   */
  LineFileFactory getLineFileFactory();

  /**
   * 设置 LineFileListener
   */
  void setLineFileListener(LineFileListener listener);

  /**
   * 获取行协议文件监听
   */
  LineFileListener getLineFileListener();

  /**
   * 自动上传超时的文件
   */
  void autoUploadExpired();
}
