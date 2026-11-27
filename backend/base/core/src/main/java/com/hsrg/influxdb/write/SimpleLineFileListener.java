package com.hsrg.influxdb.write;

import com.hsrg.core.IOUtils;
import com.hsrg.core.Utils;
import com.hsrg.influxdb.template.InfluxTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * 行协议文件监听
 */
public class SimpleLineFileListener implements LineFileListener {

  static final Consumer<File> DELETE_LINE_DISPOSE = IOUtils::delete;

  private final Logger log = LoggerFactory.getLogger(getClass());

  private InfluxTemplate template;
  /**
   * 处理line文件
   */
  private Consumer<File> lineDispose = DELETE_LINE_DISPOSE;

  /**
   * 当前线程 正在上传的文件数量
   */
  private ThreadLocal<AtomicInteger> localCounter = ThreadLocal.withInitial(AtomicInteger::new);
  /**
   * 正在上传中的文件数量
   */
  private AtomicInteger counter = new AtomicInteger();

  public SimpleLineFileListener(InfluxTemplate template) {
    this.template = template;
  }

  @Override
  public void onHandle(String db, String retentionPolicy, File line) {
    if (line.length() >= 0) {
      try {
        counter.incrementAndGet();
        localCounter.get().incrementAndGet();
        for (int i = 0; i < 3; i++) { // 如果失败了，重试2次
          try {
            template.write(db, retentionPolicy, line);
            log.info("[{}, {}], 上传line文件: {}, {}", db, retentionPolicy, line.getName(), Utils.fmtMB(line.length(), "0.000 MB"));
            getLineDispose().accept(line);
            return;//上传过直接返回，不需要再次重传
          } catch (Exception e) {
            log.warn("[{}, {}, {}], size: {}, upload line file error: {}"
                , db
                , retentionPolicy
                , line.getAbsolutePath()
                , Utils.fmtMB(line.length(), "0.00 MB")
                , e.getMessage()
                , e
            );
          }
        }
      } finally {
        localCounter.get().decrementAndGet();
        counter.decrementAndGet();
      }
    } else {
      log.info("[{}, {}] line文件不存在或长度为0: {}, len: {}, exist: {}"
          , db, retentionPolicy, line.getAbsolutePath(), line.length(), line.exists());
      if (line.exists()) {
        // 移动文件
        line.renameTo(new File(line.getParentFile(), "err_" + line.getName()));
      }
    }
  }

  public Consumer<File> getLineDispose() {
    return lineDispose;
  }

  public void setLineDispose(Consumer<File> lineDispose) {
    this.lineDispose = lineDispose;
  }

  public int getCount() {
    return counter.get();
  }

  public int getLocalCount() {
    return localCounter.get().get();
  }

}
