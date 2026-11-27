package com.hsrg.core.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalListener;
import com.hsrg.core.ProxyUtils;
import com.hsrg.core.ReflectUtils;
import com.hsrg.core.annotation.MethodReturn;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * LoadingCache
 *
 * @param <K> 键
 * @param <V> 值
 */
public interface ILoadingCache<K, V> extends LoadingCache<K, V> {

  @MethodReturn(name = "loaderMap")
  Map<K, V> getLoaderMap();

  /**
   * 创建缓存
   *
   * @param expired         写入超时
   * @param removalListener 移除监听器
   * @return 返回缓存
   */
  static <K, V> ILoadingCache<K, V> newWriteCache(Duration expired, RemovalListener<K, V> removalListener) {
    CacheBuilder<K, V> builder = CacheBuilder.<K, V>newBuilder()
        .removalListener(removalListener != null ? removalListener : (RemovalListener<K, V>) removalNotification -> {/*^_^*/})
        .expireAfterWrite(expired);
    return wrap(builder, (kvMapCacheLoader, k) -> null);
  }

  /**
   * 创建缓存
   *
   * @param expired         写入超时
   * @param removalListener 移除监听器
   * @return 返回缓存
   */
  static <K, V> ILoadingCache<K, V> newAccessCache(Duration expired, RemovalListener<K, V> removalListener) {
    CacheBuilder<K, V> builder = CacheBuilder.<K, V>newBuilder()
        .removalListener(removalListener != null ? removalListener : (RemovalListener<K, V>) removalNotification -> {/*^_^*/})
        .expireAfterAccess(expired);
    return wrap(builder, (kvMapCacheLoader, k) -> null);
  }

  static <K, V> ILoadingCache<K, V> wrap(CacheBuilder<K, V> builder,
                                         BiFunction<MapCacheLoader<K, V>, K, V> fun) {
    return wrap(builder.build(newMapLoader(fun)), new ConcurrentHashMap<>(20));
  }

  static <K, V> ILoadingCache<K, V> wrap(CacheBuilder<K, V> builder,
                                         Map<K, V> loaderMap,
                                         BiFunction<MapCacheLoader<K, V>, K, V> fun) {
    return wrap(builder.build(newMapLoader(fun)), loaderMap);
  }

  static <K, V> ILoadingCache<K, V> wrap(LoadingCache<K, V> cache, Map<K, V> loaderMap) {
    return ProxyUtils.newProxyWithMethodReturn(ILoadingCache.class
        , (proxy, method, args) -> ReflectUtils.invoke(cache, method, args)
        , new HashMap<String, Object>() {{
          put("cache", cache);
          put("loaderMap", loaderMap);
        }}
    );
  }

  static <K, V> MapCacheLoader<K, V> newMapLoader(BiFunction<MapCacheLoader<K, V>, K, V> fun) {
    return new MapCacheLoader<>(fun);
  }

  class MapCacheLoader<K, V> extends CacheLoader<K, V> {

    public final Function<K, V> fun = key -> getAbsentFun().apply(MapCacheLoader.this, key);
    public final Map<K, V> map;
    BiFunction<MapCacheLoader<K, V>, K, V> absentFun;

    public MapCacheLoader(BiFunction<MapCacheLoader<K, V>, K, V> fun) {
      this(new ConcurrentHashMap<>(), fun);
    }

    public MapCacheLoader(Map<K, V> map, BiFunction<MapCacheLoader<K, V>, K, V> absentFun) {
      this.map = map;
      this.absentFun = absentFun;
    }

    public Map<K, V> map() {
      return map;
    }

    public BiFunction<MapCacheLoader<K, V>, K, V> getAbsentFun() {
      return absentFun;
    }

    public void setAbsentFun(BiFunction<MapCacheLoader<K, V>, K, V> absentFun) {
      this.absentFun = absentFun;
    }

    @Override
    public V load(K key) throws Exception {
      return map().computeIfAbsent(key, fun);
    }
  }

}
