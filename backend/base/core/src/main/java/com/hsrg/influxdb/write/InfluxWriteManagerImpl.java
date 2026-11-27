package com.hsrg.influxdb.write;

import com.hsrg.core.*;
import com.hsrg.core.concurrent.IScheduledFuture;
import com.hsrg.core.local.LocalCache;
import com.hsrg.core.local.LocalCacheFactory;
import com.hsrg.influxdb.template.InfluxTemplate;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 行协以文件写入管理
 */
public class InfluxWriteManagerImpl implements InfluxWriteManager {

  private final Logger log = LoggerFactory.getLogger(getClass());

  private InfluxWriteOptions writeOptions;
  private InfluxTemplate template;
  private LineFileFactory lineFileFactory;
  private LineFileListener lineFileListener;

  /**
   * 缓存目录
   */
  protected File cacheDir;
  /**
   * 最大缓存大小
   */
  protected long maxCacheSize = 30 * IOUtils.MB;
  /**
   * 文件超时时长，60秒
   */
  protected long timeout = 60_000;
  /**
   * 文件写入
   */
  protected final AtomicReference<LineWriter> holder = new AtomicReference<>();
  protected final EventLoop.Single single = EventLoop.newSingle(false);//修复守护线程可能导致的bug
  protected final LocalCache<AtomicReference<File>> localLineCache = LocalCacheFactory.newWeakReferenceCache();
  protected final AtomicReference<IScheduledFuture<?>> autoChecker = new AtomicReference<>();

  public InfluxWriteManagerImpl(InfluxWriteOptions writeOptions) {
    setWriteOptions(writeOptions);
    this.maxCacheSize = writeOptions.getCacheSize() * IOUtils.MB;
    this.timeout = writeOptions.getDelay() * 1000L;
    String cacheDirName = getWriteOptions().getCacheDir();
    this.cacheDir = new File(new File(cacheDirName)
        .getAbsolutePath()
        .replace("\\", "/")
        .replace("./", "/")
        .replace("//", "/")
    );
    checkDir(cacheDir);
    // 定时检查
    this.autoChecker.set(this.single.scheduleAtFixedRate(this::checkFlush, 1, 1, TimeUnit.SECONDS));
    //ShutdownHook.register(single::shutdown);
  }

  @Override
  public void destroy() throws Exception {
    EventLoop.cancel(autoChecker.getAndSet(null));
    flushNow();
  }

  /**
   * 是否在写入线程
   */
  public boolean isInLoop() {
    return single.isInLoop();
  }

  public Future<?> inLoop(Runnable r) {
    if (isInLoop()) {
      r.run();
      return NOTHING;
    } else {
      return single.submit(r);
    }
  }

  /**
   * 写入
   */
  protected Future<?> write0(List<String> lines, final AtomicReference<File> ref) {
    if (lines.isEmpty()) return NOTHING;
    return inLoop(() -> {
      LineWriter writer = holder.get();
      if (writer == null) holder.set(writer = new LineWriter(getLineFileFactory().create(cacheDir)));
      try {
        for (String line : lines) {
          writer.writer.writeAndFlush(line, "\n");
        }
      } catch (Exception e) {
        log.error("write error: " + e.getMessage(), e);
      }
      // 检查是否需要上传
      flush(false, ref);
    });
  }

  private AtomicReference<File> getLocalLineRef() {
    AtomicReference<File> ref = localLineCache.get();
    if (ref == null) localLineCache.set(ref = new AtomicReference<>());
    else ref.set(null);
    return ref;
  }

  @Override
  public List<File> getCacheDir() {
    return Collections.singletonList(cacheDir);
  }

  @Override
  public void putSync(List<String> lines) {
    if (lines.isEmpty()) return;
    try {
      AtomicReference<File> ref = getLocalLineRef();
      write0(lines, ref).get();
      if (ref.get() != null) {
        getLineFileListener().onHandle(getDatabase(), getRetentionPolicy(), ref.get());
      }
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  public void putAsync(List<String> lines) {
    write0(lines, null);
  }

  @Override
  public void flushNow() {
    try {
      AtomicReference<File> ref = getLocalLineRef();
      inLoop(() -> flush(true, ref)).get();
      if (ref.get() != null) {
        if (isInLoop()) EventLoop.asyncIO(() -> getLineFileListener().onHandle(getDatabase(), getRetentionPolicy(), ref.get()));
        else getLineFileListener().onHandle(getDatabase(), getRetentionPolicy(), ref.get());
      }
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  public void checkFlush() {
    flush(false, null);
  }

  private Future<?> flush(boolean force, AtomicReference<File> syncRef) {
    return inLoop(() -> {
      LineWriter writer = holder.get();
      if (writer != null && writer.length() > 0 && (force || writer.valid(maxCacheSize, timeout))) {
        writer.writer.flush().close();
        holder.set(null);
        // 上传
        if (syncRef != null) {
          syncRef.set(writer.file);
        } else {
          EventLoop.asyncIO(() -> getLineFileListener().onHandle(getDatabase(), getRetentionPolicy(), writer.file));
        }
      }
    });
  }

  @Override
  public void setWriteOptions(InfluxWriteOptions writeOptions) {
    this.writeOptions = writeOptions;
  }

  @Override
  public InfluxWriteOptions getWriteOptions() {
    return writeOptions;
  }

  @Override
  public void setTemplate(InfluxTemplate template) {
    this.template = template;
  }

  @Override
  public InfluxTemplate getTemplate() {
    return template;
  }

  public void setLineFileFactory(LineFileFactory lineFileFactory) {
    this.lineFileFactory = lineFileFactory;
  }

  @Override
  public LineFileFactory getLineFileFactory() {
    return lineFileFactory;
  }

  @Override
  public void setLineFileListener(LineFileListener lineFileListener) {
    this.lineFileListener = lineFileListener;
  }

  @Override
  public LineFileListener getLineFileListener() {
    return lineFileListener;
  }

  @Override
  public void autoUploadExpired() {
    for (File cacheDir : getCacheDir()) {
      if (cacheDir.getFreeSpace() <= 50 * IOUtils.MB) return; // 磁盘空间不足50MB，则不上传数据
      long before = TimeUnit.MINUTES.toMillis(5);
      File[] lines = cacheDir.listFiles(f -> f.length() > 0 // 长度大于0
          && !f.getName().startsWith("backup_") // 过滤掉备份数据
          && f.getName().endsWith(getWriteOptions().getSuffix()) // line文件
          && TimeUtils.diffNow(f.lastModified()) >= before // 最近更新的时间超过10分钟
      );
      if (lines != null) {
        for (File line : lines) {
          try {
            String db = getDatabase();
            String retentionPolicy = getRetentionPolicy();
            log.info("自动上传line文件， [{}, {}], name: {}, length: {}", db, retentionPolicy, line.getName(), Utils.fmtMB(line.length(), "0.00MB"));
            getLineFileListener().onHandle(db, retentionPolicy, line);
          } catch (Exception e) {
            log.error("AutoUploadLineFile error!", e);
          }
        }
      }
    }
  }

  static class LineWriter {

    final File file;
    final IWriter writer;
    final long activeAt;

    public LineWriter(File file) {
      this(file, StandardCharsets.UTF_8);
    }

    public LineWriter(File file, Charset charset) {
      this.file = IOUtils.createFile(file);
      this.writer = IWriter.newFileWriter(file, charset);
      this.activeAt = System.currentTimeMillis();
    }

    public long length() {
      return file.length();
    }

    /**
     * 是否可上传文件
     *
     * @param maxSize 最大长度
     * @param timeout 文件超时
     * @return 返回是否可上传
     */
    public boolean valid(long maxSize, long timeout) {
      return length() >= maxSize || TimeUtils.diffNow(activeAt) >= timeout;
    }

  }


  static final Future<?> NOTHING = new Future<Object>() {

    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
      return false;
    }

    @Override
    public boolean isCancelled() {
      return false;
    }

    @Override
    public boolean isDone() {
      return false;
    }

    @Override
    public Object get() {
      return null;
    }

    @Override
    public Object get(long timeout, @NotNull TimeUnit unit) {
      return null;
    }
  };

  static void checkDir(File cacheDir) {
    final File tmp = new File(cacheDir, IdUtils.uuid() + ".tmp");
    try {
      LineWriter tmpWriter = new LineWriter(tmp);
      tmpWriter.writer.writeAndFlush("test line...");
      tmpWriter.writer.close();
    } catch (Exception e) {
      throw new IllegalArgumentException("无法创建line文件，请检查目录配置: " + cacheDir + ", error: " + e.getMessage());
    } finally {
      IOUtils.delete(tmp);
    }
  }

}
