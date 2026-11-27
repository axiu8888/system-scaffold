package com.hsrg.spring.aop.log;

import com.alibaba.fastjson.JSONObject;

public interface HttpLoggingCustomizer {

  /**
   * 是否打印日志，默认为true
   */
  default boolean printable() {
    return true;
  }

  /**
   * 处理请求日志
   *
   * @param handler 处理器
   * @param args    参数
   */
  void customize(HttpLoggingHandler handler, JSONObject args);

  /**
   * 创建日志打印的自定义处理对象
   */
  static HttpLoggingCustomizer newCustomizer() {
    return new SimpleHttpLoggingCustomizer();
  }

}
