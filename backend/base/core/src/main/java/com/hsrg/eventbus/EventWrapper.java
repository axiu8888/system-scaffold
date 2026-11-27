package com.hsrg.eventbus;

public interface EventWrapper {

  /**
   * 包装对象
   *
   * @param original 元消息
   * @return 返回被包装的对象
   */
  Object wrap(Object original);





}
