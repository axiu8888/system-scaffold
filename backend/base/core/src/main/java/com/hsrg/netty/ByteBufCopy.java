package com.hsrg.netty;

import com.hsrg.core.BufCopy;
import io.netty.buffer.ByteBuf;

/**
 * 读取 ByteBuf
 */
public interface ByteBufCopy extends BufCopy {

  /**
   * 读取数据
   *
   * @param data 数据
   * @return 返回读取的数据
   */
  default byte[] copy(ByteBuf data) {
    return copy(data, true);
  }

  /**
   * 读取数据
   *
   * @param data  数据
   * @param local 是否使用本地缓存
   * @return 返回读取的数据
   */
  default byte[] copy(ByteBuf data, boolean local) {
    return copy(data, local, false);
  }

  /**
   * 读取数据，并重置读取标记
   *
   * @param data 数据
   * @return 返回读取的数据
   */
  default byte[] copyAndReset(ByteBuf data) {
    return copyAndReset(data, true);
  }

  /**
   * 读取数据，并重置读取标记
   *
   * @param data  数据
   * @param local 是否使用本地缓存
   * @return 返回读取的数据
   */
  default byte[] copyAndReset(ByteBuf data, boolean local) {
    return copy(data, local, true);
  }

  /**
   * 读取数据，并重置读取标记
   *
   * @param data 数据
   * @param size 缓冲区大小
   * @return 返回读取的数据
   */
  default byte[] copyAndReset(ByteBuf data, int size) {
    return copyAndReset(data, size, false);
  }

  /**
   * 读取数据，并重置读取标记
   *
   * @param data  数据
   * @param size  缓冲区大小
   * @param local 是否使用本地缓存
   * @return 返回读取的数据
   */
  default byte[] copyAndReset(ByteBuf data, int size, boolean local) {
    return copy(data, size, local, true);
  }

  /**
   * 读取数据，并重置读取位置
   *
   * @param data 数据
   * @param size 缓冲区大小
   * @return 返回读取的字节
   */
  default byte[] copy(ByteBuf data, int size) {
    return copy(data, size, false, false);
  }

  /**
   * 读取数据
   *
   * @param data  数据
   * @param local 是否使用本地缓存
   * @param reset 是否重置读取位置
   * @return 返回读取的数据
   */
  default byte[] copy(ByteBuf data, boolean local, boolean reset) {
    return copy(data, data.readableBytes(), local, reset);
  }

  /**
   * 读取数据，并重置读取位置
   *
   * @param data  数据
   * @param size  缓冲区大小
   * @param local 是否使用本地缓冲
   * @return 返回读取的字节
   */
  default byte[] copy(ByteBuf data, int size, boolean local) {
    return copy(data, size, local, false);
  }

  /**
   * 读取数据，并重置读取位置
   *
   * @param data  数据
   * @param size  缓冲区大小
   * @param local 是否使用本地缓冲
   * @param reset 是否重置读取位置
   * @return 返回读取的字节
   */
  default byte[] copy(ByteBuf data, int size, boolean local, boolean reset) {
    byte[] buf = getCache(size, local);
    if (reset) {
      data.markReaderIndex();
      data.readBytes(buf);
      data.resetReaderIndex();
    } else {
      data.readBytes(buf);
    }
    return buf;
  }

  static ByteBufCopy newBufCopy() {
    return new SimpleBufCopy();
  }

  class SimpleBufCopy extends BufCopy.SimpleBufCopy implements ByteBufCopy {
  }

}
