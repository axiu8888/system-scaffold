package com.hsrg.influxdb.write;

import com.alibaba.fastjson.JSON;
import com.google.common.cache.*;
import com.hsrg.core.DateFmtter;
import com.hsrg.core.IOUtils;
import com.hsrg.core.TimeUtils;
import com.hsrg.core.Utils;
import com.hsrg.influxdb.InfluxOptions;
import com.hsrg.influxdb.dto.QueryResult;
import com.hsrg.influxdb.template.InfluxTemplate;
import com.hsrg.spring.BeanHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 分库写入
 */
@Slf4j
public class ShardingInfluxWriteManager implements InfluxWriteManager {

  final LoadingCache<String, InfluxWriteManager> managerCache = CacheBuilder.newBuilder()
      .expireAfterWrite(1, TimeUnit.HOURS)
      .removalListener((RemovalListener<String, InfluxWriteManager>) notification -> {
        if (notification.getCause() == RemovalCause.REPLACED) return;
        InfluxWriteManager manager = notification.getValue();
        try {
          manager.destroy();
        } catch (Exception e) {
          //ignore
        }
        log.debug("removalListener ===> wasEvicted: {}, key: {}, value: {}, clause: {}"
            , notification.wasEvicted()
            , notification.getKey()
            , notification.getValue().getDatabase()
            , notification.getCause()
        );
      })
      .build(new CacheLoader<String, InfluxWriteManager>() {
        @Override
        public InfluxWriteManager load(String db) throws Exception {
          return null;
        }
      });


  final InfluxOptions options;

  protected InfluxWriteOptions writeOptions;
  private InfluxTemplate template;
  private LineFileFactory lineFileFactory;
  private LineFileListener lineFileListener;


  public ShardingInfluxWriteManager(InfluxOptions options,
                                    InfluxWriteOptions writeOptions) {
    this.options = options;
    this.writeOptions = writeOptions;
  }

  public InfluxOptions getOptions() {
    return options;
  }

  private void write0(List<String> lines, boolean async) {
    lines.stream()
        .flatMap(line -> Stream.of(line.split("\n")))
        .filter(StringUtils::isNotBlank)
        .forEach(line -> {
          long time = Long.parseLong(line.substring(line.lastIndexOf(" ") + 1).trim()) / 1_000_000L;
          String shardingDB = getDatabase() + DateFmtter.fmtUtc(time, "_yyyy");
          InfluxWriteManager manager = managerCache.getIfPresent(shardingDB);
          if (manager == null) {
            synchronized (this) {
              manager = managerCache.getIfPresent(shardingDB);
              if (manager == null) {
                QueryResult createDbQr = getTemplate().createDatabase(shardingDB);//直接创建数据库
                log.debug("[influxdb] create sharding database: {}, result: {}", shardingDB, JSON.toJSONString(createDbQr));
                InfluxWriteOptions copy = BeanHelper.copy(getWriteOptions());
                copy.setCacheDir((new File(getWriteOptions().getCacheDir() + "/" + shardingDB).getAbsolutePath())
                    .replace("\\", "/")
                    .replace("./", "/")
                    .replace("//", "/"));
                copy.setShardingDb(shardingDB);
                copy.setShardingRetentionPolicy(getTemplate().getRetentionPolicy());
                final InfluxWriteManagerImpl newManager = new SubInfluxWriteManager(copy);
                newManager.setTemplate(getTemplate());
                newManager.setLineFileFactory(getLineFileFactory());
                newManager.setLineFileListener(getLineFileListener());

                // 缓存
                managerCache.put(shardingDB, manager = newManager);
              }
            }
          }
          managerCache.put(shardingDB, manager);
          if (async) manager.putAsync(line);
          else manager.putSync(line);
        });
  }

  @Override
  public List<File> getCacheDir() {
    return managerCache.asMap()
        .values()
        .stream()
        .flatMap(m -> m.getCacheDir().stream())
        .collect(Collectors.toList());
  }

  @Override
  public void putSync(List<String> lines) {
    write0(lines, false);
  }


  @Override
  public void putAsync(List<String> lines) {
    write0(lines, true);
  }

  @Override
  public void flushNow() {
    managerCache.asMap().forEach((k, v) -> {
      if (v != null)
        v.flushNow();
    });
  }

  @Override
  public void checkFlush() {
    managerCache.asMap().forEach((k, v) -> {
      if (v != null)
        v.checkFlush();
    });
  }

  @Override
  public InfluxWriteOptions getWriteOptions() {
    return writeOptions;
  }

  @Override
  public void setWriteOptions(InfluxWriteOptions writeOptions) {
    this.writeOptions = writeOptions;
  }

  @Override
  public void setTemplate(InfluxTemplate template) {
    this.template = template;
  }

  @Override
  public InfluxTemplate getTemplate() {
    return template;
  }

  @Override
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
            String db = cacheDir.getParentFile().getName();
            String retentionPolicy = getRetentionPolicy();
            log.info("自动上传line文件， [{}, {}], name: {}, length: {}", db, retentionPolicy, line.getName(), Utils.fmtMB(line.length(), "0.00MB"));
            getTemplate().write(db, retentionPolicy, line);
            line.delete();
          } catch (Exception e) {
            log.error("AutoUploadLineFile error!", e);
          }
        }
      }
    }
  }

  static class SubInfluxWriteManager extends InfluxWriteManagerImpl {

    public SubInfluxWriteManager(InfluxWriteOptions writeOptions) {
      super(writeOptions);
    }

    @Override
    public String getDatabase() {
      return getWriteOptions().getShardingDb();
    }

    @Override
    public String getRetentionPolicy() {
      return getWriteOptions().getShardingRetentionPolicy();
    }

  }



}
