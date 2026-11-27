package com.hsrg.core;

import com.hsrg.core.executable.Instantiator;
import com.hsrg.core.functions.IFunction;
import com.hsrg.core.functions.IRunnable;
import jakarta.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.UnknownHostException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 异常处理
 */
public class CatchUtils {

  /**
   * 查找匹配的异常链
   */
  public static Throwable find(Throwable e, Predicate<Throwable> filter) {
    Throwable ee = e;
    while (!filter.test(ee)) {
      ee = ee.getCause();
    }
    return ee;
  }

  /**
   * 查找父级异常
   */
  public static Throwable findRoot(Throwable e) {
    return find(e, ee -> StringUtils.isNotBlank(ee.getMessage()) || ee.getCause() == null);
  }

  /**
   * 抛出异常
   *
   * @param e    异常
   * @param type 要求的异常类型
   * @return 返回异常对象
   */
  public static RuntimeException throwing(Throwable e, Class<? extends RuntimeException> type) {
    Throwable root = findRoot(e);
    return root.getClass().isAssignableFrom(type)
        ? ((RuntimeException) root)
        : Instantiator.get().create(type, root.getMessage(), root);
  }

  /**
   * 抛出异常
   *
   * @param e          异常
   * @param mappedFunc 映射函数
   * @return 返回异常对象
   */
  public static RuntimeException throwing(Throwable e, IFunction<Throwable, RuntimeException> mappedFunc) {
    if (!(e instanceof RuntimeException)) {
      try {
        return mappedFunc.apply(e);
      } catch (Throwable ex) {
        return new IllegalStateException(ex.getMessage(), ex);
      }
    }
    return (RuntimeException) e;
  }

  /**
   * try{} catch(e){}
   */
  public static <T> T tryThrow(Callable<T> call) {
    return tryThrow(call, IllegalStateException.class);
  }

  /**
   * try{} catch(e){}
   */
  public static <T> T tryThrow(Callable<T> call, Class<? extends RuntimeException> exception) {
    try {
      return call.call();
    } catch (Exception e) {
      throw throwing(e, exception);
    }
  }

  /**
   * try{} catch(e){}
   */
  public static void tryThrow(IRunnable r) {
    tryThrow(r, IllegalStateException.class);
  }

  /**
   * try{} catch(e){}
   */
  public static void tryThrow(IRunnable r, Class<? extends RuntimeException> exception) {
    try {
      r.run();
    } catch (Throwable e) {
      throw throwing(e, exception);
    }
  }

  /**
   * try{} catch(e){}
   */
  public static <T> T tryThrow(Callable<T> r, Function<Exception, T> mappedFunc) {
    try {
      return r.call();
    } catch (Exception e) {
      return mappedFunc.apply(e);
    }
  }

  /**
   * try{} catch(e){}
   */
  public static void tryThrow(IRunnable r, Consumer<Throwable> mappedFunc) {
    try {
      r.run();
    } catch (Throwable e) {
      mappedFunc.accept(e);
    }
  }

  public static void ignore(IRunnable r) {
    try {
      r.run();
    } catch (Exception ignored) {}
  }

  public static <T> T ignore(Callable<T> call) {
    return ignore(call, null);
  }

  public static <T> T ignore(Callable<T> call, T defaultValue) {
    try {
      return call.call();
    } catch (Throwable e) {
      return defaultValue;
    }
  }


  public static String getLogStackTrace(@Nullable Throwable tr) {
    if (tr == null) {
      return "";
    }

    // This is to reduce the amount of log spew that apps do in the non-error
    // condition of the network being unavailable.
    Throwable t = tr;
    while (t != null) {
      if (t instanceof UnknownHostException) {
        return "";
      }
      t = t.getCause();
    }

    StringWriter sw = new StringWriter();
    PrintWriter pw = new PrintWriter(sw);
    tr.printStackTrace(pw);
    pw.flush();
    return sw.toString();
  }

}
