package com.hsrg.core;


import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 文件写入功能
 */
public class FileWriterImpl implements IWriter, AttributeMap {

  private final File source;
  private final Map<String, Object> attributes = new ConcurrentHashMap<>();
  private volatile BufferedOutputStream2 out;

  private Charset charset;

  public FileWriterImpl(File source) {
    this(source, StandardCharsets.UTF_8);
  }

  public FileWriterImpl(File source, Charset charset) {
    this(source, false, charset);
  }

  public FileWriterImpl(File source, boolean append) {
    this(source, append, StandardCharsets.UTF_8);
  }

  public FileWriterImpl(File source, boolean append, Charset charset) {
    this.source = source;
    this.charset = charset;
    this.out = wrapBos(source, append);
  }

  /**
   * 附加属性的集合
   */
  @Override
  public Map<String, Object> attrs() {
    return attributes;
  }

  public Charset getCharset() {
    return charset;
  }

  public void setCharset(Charset charset) {
    this.charset = charset;
  }

  public File getSource() {
    return source;
  }

  /**
   * 长度
   */
  public long length() {
    return getSource().length();
  }

  /**
   * 路径
   */
  public String path() {
    return getSource().getAbsolutePath();
  }

  /**
   * 父目录
   */
  public File parent() {
    return getSource().getParentFile();
  }

  /**
   * 输出流
   */
  public BufferedOutputStream2 out() {
    return out;
  }

  /**
   * 写入数据
   *
   * @param buf    字节缓冲
   * @param offset 偏移量
   * @param len    长度
   * @param flush  是否刷新
   */
  protected FileWriterImpl write0(byte[] buf, int offset, int len, boolean flush) {
    try {
      out().write(buf, offset, len);
      if (flush) {
        out().flush();
      }
      return this;
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  /**
   * 刷新
   */
  protected void flush0() {
    try {
      out().flush();
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  /**
   * 刷新
   */
  @Override
  public FileWriterImpl flush() {
    synchronized (this) {
      flush0();
    }
    return this;
  }

  @Override
  public void open() {
    synchronized (this) {
      BufferedOutputStream2 bos = out();
      if(bos.isClosed()) {
        this.out = wrapBos(getSource(), true);
      }
    }
  }

  /**
   * 写入数据
   *
   * @param str 字符串
   */
  @Override
  public FileWriterImpl write(String str) {
    return write(str.getBytes(getCharset()));
  }

  /**
   * 写入数据
   *
   * @param strings 字符串
   */
  @Override
  public FileWriterImpl write(String... strings) {
    for (String str : strings) {
      write(str.getBytes(getCharset()));
    }
    return this;
  }

  /**
   * 写入数据
   *
   * @param buf 字节缓冲
   */
  @Override
  public FileWriterImpl write(byte[] buf) {
    return write(buf, 0, buf.length);
  }

  /**
   * 写入数据
   *
   * @param array 字节缓冲
   */
  @Override
  public FileWriterImpl write(byte[]... array) {
    for (byte[] buf : array) {
      write(buf);
    }
    return this;
  }

  /**
   * 写入数据
   *
   * @param buf    字节缓冲
   * @param offset 偏移量
   * @param len    长度
   */
  @Override
  public FileWriterImpl write(byte[] buf, int offset, int len) {
    synchronized (this) {
      write0(buf, offset, len, false);
    }
    return this;
  }

  /**
   * 写入并刷新
   *
   * @param str 字符串
   */
  @Override
  public FileWriterImpl writeAndFlush(String str) {
    return writeAndFlush(str.getBytes(getCharset()));
  }

  @Override
  public FileWriterImpl writeAndFlush(String... strings) {
    synchronized (this) {
      for (int i = 0; i < strings.length; i++) {
        byte[] buf = strings[i].getBytes(getCharset());
        write0(buf, 0, buf.length, i == (strings.length - 1));
      }
    }
    return this;
  }

  /**
   * 写入并刷新
   *
   * @param array 字节缓冲
   */
  @Override
  public FileWriterImpl writeAndFlush(byte[]... array) {
    synchronized (this) {
      for (byte[] buf : array) {
        write0(buf, 0, buf.length, false);
      }
      flush0();
    }
    return this;
  }

  /**
   * 写入并刷新
   *
   * @param buf 字节缓冲
   */
  @Override
  public FileWriterImpl writeAndFlush(byte[] buf) {
    return writeAndFlush(buf, 0, buf.length);
  }

  /**
   * 写入并刷新
   *
   * @param buf    字节缓冲
   * @param offset 偏移量
   * @param len    长度
   */
  @Override
  public FileWriterImpl writeAndFlush(byte[] buf, int offset, int len) {
    synchronized (this) {
      write0(buf, offset, len, true);
    }
    return this;
  }

  /**
   * 关闭输出流
   */
  @Override
  public void close() {
    synchronized (this) {
      IOUtils.closeQuietly(out());
    }
  }


  public static BufferedOutputStream2 wrapBos(File f, boolean append) {
    try {
      return new BufferedOutputStream2(new FileOutputStream(f, append));
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  public static class BufferedOutputStream2 extends BufferedOutputStream {

    private volatile boolean closed = false;

    public BufferedOutputStream2(OutputStream out) {
      super(out);
    }

    public BufferedOutputStream2(OutputStream out, int size) {
      super(out, size);
    }

    @Override
    public void close() throws IOException {
      synchronized (this) {
        this.closed = true;
        super.close();
      }
    }

    public boolean isClosed() {
      return closed;
    }
  }

}