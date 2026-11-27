package com.hsrg.core;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public interface IWriter extends AutoCloseable {

  /**
   * 写入数据
   *
   * @param str 字符串
   */
  IWriter write(String str);

  /**
   * 写入数据
   *
   * @param strings 字符串
   */
  IWriter write(String... strings);

  /**
   * 写入数据
   *
   * @param buf 字节缓冲
   */
  IWriter write(byte[] buf);

  /**
   * 写入数据
   *
   * @param array 字节缓冲
   */
  IWriter write(byte[]... array);

  /**
   * 写入数据
   *
   * @param buf    字节缓冲
   * @param offset 偏移量
   * @param len    长度
   */
  IWriter write(byte[] buf, int offset, int len);

  /**
   * 写入并刷新
   *
   * @param str 字符串
   */
  IWriter writeAndFlush(String str);

  /**
   * 写入并刷新
   *
   * @param strings 字符串
   */
  IWriter writeAndFlush(String... strings);

  /**
   * 写入并刷新
   *
   * @param array 字节缓冲
   */
  IWriter writeAndFlush(byte[]... array);

  /**
   * 写入并刷新
   *
   * @param buf 字节缓冲
   */
  IWriter writeAndFlush(byte[] buf);

  /**
   * 写入并刷新
   *
   * @param buf    字节缓冲
   * @param offset 偏移量
   * @param len    长度
   */
  IWriter writeAndFlush(byte[] buf, int offset, int len);

  /**
   * 刷新
   */
  IWriter flush();

  /**
   * 重新打开
   */
  void open();

  /**
   * 关闭
   */
  @Override
  void close();

  /**
   * 长度
   */
  long length();


  /**
   * 创建文件写入器
   *
   * @param file 文件
   * @return 返回文件写入器
   */
  static IWriter newFileWriter(String file) {
    return newFileWriter(file, StandardCharsets.UTF_8);
  }

  /**
   * 创建文件写入器
   *
   * @param file 文件
   * @return 返回文件写入器
   */
  static IWriter newFileWriter(File file) {
    return newFileWriter(file, StandardCharsets.UTF_8);
  }

  /**
   * 创建文件写入器
   *
   * @param file 文件
   * @return 返回文件写入器
   */
  static IWriter newFileWriter(String file, Charset charset) {
    return newFileWriter(new File(file), charset);
  }

  /**
   * 创建文件写入器
   *
   * @param file 文件
   * @return 返回文件写入器
   */
  static IWriter newFileWriter(File file, Charset charset) {
    return new FileWriterImpl(file, charset);
  }

  /**
   * 创建文件写入器
   *
   * @param file 文件
   * @return 返回文件写入器
   */
  static IWriter newFileWriter(File file, boolean append) {
    return newFileWriter(file, append, StandardCharsets.UTF_8);
  }

  /**
   * 创建文件写入器
   *
   * @param file 文件
   * @return 返回文件写入器
   */
  static IWriter newFileWriter(File file, boolean append, Charset charset) {
    return new FileWriterImpl(file, append, charset);
  }

}
