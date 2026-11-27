package com.hsrg.influxdb.write;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "com.hsrg.influxdb.write")
public class InfluxWriteOptions {
  /**
   * 是否启用分片存储，默认不启用
   */
  private boolean shardingEnable = false;
  /**
   * 分片存储的数据库，自动设置（无需配置）
   */
  private String shardingDb;
  /**
   * 分片存储的保留策略，自动设置（无需配置）
   */
  private String shardingRetentionPolicy;
  /**
   * 缓存大小(MB)
   */
  private Integer cacheSize = 50;
  /**
   * 延迟时长(秒)，默认30秒
   */
  private Integer delay = 30;
  /**
   * 缓存目录，默认 .tmp/lines
   */
  private String cacheDir = ".tmp/lines";
  /**
   * 是否自动上传，默认false
   */
  private boolean autoUpload = true;
  /**
   * 文件后缀，默认是 “.line”
   */
  private String suffix = ".line";

  public boolean isShardingEnable() {
    return shardingEnable;
  }

  public void setShardingEnable(boolean shardingEnable) {
    this.shardingEnable = shardingEnable;
  }

  public String getShardingDb() {
    return shardingDb;
  }

  public void setShardingDb(String shardingDb) {
    this.shardingDb = shardingDb;
  }

  public String getShardingRetentionPolicy() {
    return shardingRetentionPolicy;
  }

  public void setShardingRetentionPolicy(String shardingRetentionPolicy) {
    this.shardingRetentionPolicy = shardingRetentionPolicy;
  }

  public Integer getCacheSize() {
    return cacheSize;
  }

  public void setCacheSize(Integer cacheSize) {
    this.cacheSize = cacheSize;
  }

  public Integer getDelay() {
    return delay;
  }

  public void setDelay(Integer delay) {
    this.delay = delay;
  }

  public String getCacheDir() {
    return cacheDir;
  }

  public void setCacheDir(String cacheDir) {
    this.cacheDir = cacheDir;
  }

  public boolean isAutoUpload() {
    return autoUpload;
  }

  public void setAutoUpload(boolean autoUpload) {
    this.autoUpload = autoUpload;
  }

  public String getSuffix() {
    return suffix;
  }

  public void setSuffix(String suffix) {
    this.suffix = suffix;
  }
}
