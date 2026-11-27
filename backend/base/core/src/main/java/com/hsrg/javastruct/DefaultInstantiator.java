package com.hsrg.javastruct;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

/**
 * 默认的实例化器
 */
public class DefaultInstantiator implements Instantiator {
  /**
   * 创建对象
   *
   * @param type 对象类型
   * @return 返回创建的对象
   */
  @Override
  public Object create(Class<?> type) {
    try {
      Constructor<?>[] constructors = type.getConstructors();
      for (Constructor<?> c : constructors) {
        if (c.getParameterCount() == 0) {
          c.setAccessible(true);
          return c.newInstance();
        }
      }
      return type.newInstance();
    } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
      throw new IllegalStateException(e);
    }
  }
}
