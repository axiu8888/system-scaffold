package com.hsrg.influxdb.write;

import com.hsrg.core.DateFmtter;
import com.hsrg.core.IOUtils;
import com.hsrg.core.IdUtils;

import java.io.File;

/**
 * 文件工厂
 */
public interface LineFileFactory {

  LineFileFactory INSTANCE = (dir) -> IOUtils.createFile(dir, generateName() + ".line");

  /**
   * 创建新文件
   *
   * @param dir 目录
   * @return 返回创建的文件
   */
  File create(File dir);



  static String generateName() {
    //return IdUtils.uuid();
    return DateFmtter.fmtNow("yyyyMMddHHmmss") + "__" + IdUtils.uuid().substring(0, 10);
  }
}
