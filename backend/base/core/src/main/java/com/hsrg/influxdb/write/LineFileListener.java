package com.hsrg.influxdb.write;

import java.io.File;

/**
 * 监听
 */
public interface LineFileListener {

  /**
   * 处理读取的数据包
   *
   * @param db              数据库
   * @param retentionPolicy 保留策略
   * @param file            行协议文件
   */
  void onHandle(String db, String retentionPolicy, File file);

}
