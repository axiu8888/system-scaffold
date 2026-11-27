package com.hsrg.influxdb.write;

import com.hsrg.core.EventLoop;
import com.hsrg.core.IOUtils;
import com.hsrg.core.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;

import java.io.File;
import java.util.concurrent.TimeUnit;

/**
 * 程序启动时自动写入的监听
 */
public class AutoWriteListener implements ApplicationListener<ApplicationReadyEvent> {

  private final Logger log = LoggerFactory.getLogger(getClass());

  private InfluxWriteManager writeManager;

  public AutoWriteListener() {
  }

  public AutoWriteListener(InfluxWriteManager writeManager) {
    this.writeManager = writeManager;
  }

  @Override
  public void onApplicationEvent(ApplicationReadyEvent event) {
    InfluxWriteOptions writeOptions = writeManager.getWriteOptions();
    if (writeOptions.isAutoUpload()) {
      EventLoop.asyncIOFixedRate(() -> writeManager.autoUploadExpired(), 1, 1, TimeUnit.MINUTES);
    }

    // 检测磁盘空间
    EventLoop.asyncIOFixedRate(() -> {
      final File cacheDir = new File(writeOptions.getCacheDir());
      if (cacheDir.getTotalSpace() > 0 && cacheDir.getFreeSpace() <= IOUtils.ofGB(1)) {
        log.error("磁盘空间不足1GB: {}", Utils.fmtGB(cacheDir.getFreeSpace(), "0.0000GB"));
      }
    }, 1, 1, TimeUnit.MINUTES);
  }

}
