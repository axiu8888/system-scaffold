package com.hsrg.minio;

import com.hsrg.core.cache.ILoadingCache;

import java.time.Duration;

/**
 * MinIO 模板
 */
public class MinioTemplateImpl implements MinioTemplate {

  private MinioOptions options;

  private IMinioClient client;

  final ILoadingCache<String, Boolean> bucketCache = ILoadingCache.newWriteCache(Duration.ofMinutes(1), null);

  public MinioTemplateImpl() {
  }

  public MinioTemplateImpl(MinioOptions options, IMinioClient client) {
    this.options = options;
    this.client = client;
  }

  @Override
  public MinioOptions getOptions() {
    return options;
  }

  @Override
  public void setOptions(MinioOptions options) {
    this.options = options;
  }

  @Override
  public IMinioClient getClient() {
    return client;
  }

  @Override
  public void setClient(IMinioClient client) {
    this.client = client;
  }

  @Override
  public void requireBucketExist(String bucketName) {
    if (Boolean.TRUE.equals(bucketCache.getIfPresent(bucketName))) return;
    MinioTemplate.super.requireBucketExist(bucketName);
    bucketCache.put(bucketName, true);
  }

}
