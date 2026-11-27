package com.hsrg.core;

import com.hsrg.core.concurrent.IFuture;
import com.hsrg.core.concurrent.IScheduledFuture;
import com.hsrg.core.concurrent.cron.CronExpression;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.ParseException;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;


/**
 * 线程池
 */
public interface EventLoop extends ExecutorService, ScheduledExecutorService {

  ScheduledExecutorService executor();

  @Override
  default IScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
    return wrap(executor().schedule(wrap(command), delay, unit));
  }

  @Override
  default <V> ScheduledFuture<V> schedule(Callable<V> callable, long delay, TimeUnit unit) {
    return executor().schedule(wrap(callable), delay, unit);
  }

  @Override
  default IScheduledFuture<?> scheduleAtFixedRate(Runnable command, long initialDelay, long period, TimeUnit unit) {
    return wrap(executor().scheduleAtFixedRate(wrap(command), initialDelay, period, unit));
  }

  @Override
  default IScheduledFuture<?> scheduleWithFixedDelay(Runnable command, long initialDelay, long delay, TimeUnit unit) {
    return wrap(executor().scheduleWithFixedDelay(wrap(command), initialDelay, delay, unit));
  }

  @Override
  default void shutdown() {
    executor().shutdown();
  }

  @Override
  default List<Runnable> shutdownNow() {
    return executor().shutdownNow();
  }

  @Override
  default boolean isShutdown() {
    return executor().isShutdown();
  }

  @Override
  default boolean isTerminated() {
    return executor().isTerminated();
  }

  @Override
  default boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
    return executor().awaitTermination(timeout, unit);
  }

  @Override
  default <T> IFuture<T> submit(Callable<T> task) {
    return wrap(executor().submit(wrap(task)));
  }

  @Override
  default <T> IFuture<T> submit(Runnable task, T result) {
    return wrap(executor().submit(wrap(task), result));
  }

  @Override
  default IFuture<?> submit(Runnable task) {
    return wrap(executor().submit(wrap(task)));
  }

  @Override
  default <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks) throws InterruptedException {
    return executor().invokeAll(wrap(tasks));
  }

  @Override
  default <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) throws InterruptedException {
    return executor().invokeAll(wrap(tasks), timeout, unit);
  }

  @Override
  default <T> T invokeAny(Collection<? extends Callable<T>> tasks) throws InterruptedException, ExecutionException {
    return executor().invokeAny(wrap(tasks));
  }

  @Override
  default <T> T invokeAny(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
    return executor().invokeAny(wrap(tasks), timeout, unit);
  }

  @Override
  default void execute(Runnable command) {
    executor().execute(wrap(command));
  }


  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */

  /**
   * 执行cron调度
   *
   * @param cronExpression cron表达式
   * @param task           任务
   * @return 返回调度
   */
  default ScheduledFuture<?> scheduleCron(String cronExpression, Runnable task) {
    try {
      return scheduleCron(new CronExpression(cronExpression), task, false);
    } catch (ParseException e) {
      throw new IllegalArgumentException("无效的Cron表达式: " + cronExpression, e);
    }
  }

  /**
   * 执行cron调度
   *
   * @param cron     cron表达式
   * @param task     任务
   * @param startNow 是否立即执行一次
   * @return 返回调度
   */
  default ScheduledFuture<?> scheduleCron(final CronExpression cron, Runnable task, boolean startNow) {
    final AtomicInteger index = new AtomicInteger(0);
    return schedule(new Runnable() {
      @Override
      public void run() {
        final Date afterTime = new Date();
        Date nextTime = cron.getNextValidTimeAfter(afterTime);
        if (nextTime != null) {
          long delay = nextTime.getTime() - afterTime.getTime();
          schedule(this, delay, TimeUnit.MILLISECONDS);
        }
        try {
          if (index.incrementAndGet() == 1 && !startNow) return;//首次不调用
          task.run();
        } catch (Throwable e) {
          Global.log.error(e.getMessage(), e);
        }
      }
    }, 0, TimeUnit.MILLISECONDS);
  }

  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */

  /**
   * 包裹 Runnable。
   * <p>
   * {@link VirtualMachineError}（含 OOM）只记录不二次抛出，避免单线程池 worker 被打死且内存紧张时无法补线程，
   * 导致整个 EventLoop 永久空转。
   */
  static Runnable wrap(Runnable task) {
    return () -> {
      try {
        task.run();
      } catch (Throwable e) {
        Global.log.error(e.getMessage(), e);
        if (e instanceof VirtualMachineError) {
          return;
        }
        throw e;
      }
    };
  }

  /**
   * 包裹 Callable。
   * <p>
   * {@link VirtualMachineError}（含 OOM）只记录不二次抛出，原因同 {@link #wrap(Runnable)}。
   */
  static <T> Callable<T> wrap(Callable<T> task) {
    return () -> {
      try {
        return task.call();
      } catch (Throwable e) {
        Global.log.error(e.getMessage(), e);
        if (e instanceof VirtualMachineError) {
          return null;
        }
        throw e;
      }
    };
  }

  /**
   * 包裹 Callable
   *
   * @param tasks 任务
   * @param <T>   返回类型
   * @return 返回结果
   */
  static <T> Collection<? extends Callable<T>> wrap(Collection<? extends Callable<T>> tasks) {
    return tasks.stream().map(EventLoop::wrap).collect(Collectors.toList());
  }

  /**
   * 包裹 Future
   *
   * @param future 任务
   * @param <V>    返回类型
   * @return 返回结果
   */
  static <V> IFuture<V> wrap(Future<V> future) {
    return IFuture.wrap(future);
  }

  /**
   * 包裹 ScheduledFuture
   *
   * @param future 任务
   * @param <V>    返回类型
   * @return 返回结果
   */
  static <V> IScheduledFuture<V> wrap(ScheduledFuture<V> future) {
    return IScheduledFuture.wrap(future);
  }

  /**
   * 取消调度
   *
   * @param sf 调度任务
   * @return 返回是否取消
   */
  static boolean cancel(ScheduledFuture<?> sf) {
    return sf != null && sf.cancel(true);
  }

  /**
   * 创建线程池
   *
   * @param namePrefix 线程名称前缀
   * @param daemon     是否为守护线程
   * @return 返回线程工厂
   */
  static ThreadFactory newThreadFactory(String namePrefix, boolean daemon) {
    return newThreadFactory(namePrefix, daemon, Thread.NORM_PRIORITY);
  }

  /**
   * 创建线程池
   *
   * @param namePrefix 线程名称前缀
   * @param daemon     是否为守护线程
   * @param priority   线程优先级
   * @return 返回线程工厂
   */
  static ThreadFactory newThreadFactory(String namePrefix, boolean daemon, int priority) {
    final AtomicInteger threadNumber = new AtomicInteger(1);
    final ThreadGroup group = Thread.currentThread().getThreadGroup();
    return r -> {
      Thread t = new Thread(group
          , r
          , namePrefix + threadNumber.getAndIncrement()
          , 0
      );
      t.setDaemon(daemon);
      if (t.getPriority() != priority) t.setPriority(priority);
      return t;
    };
  }

  /**
   * CPU数量
   */
  static int coreSize() {
    return Runtime.getRuntime().availableProcessors();
  }

  /**
   * 获取线程名
   */
  static String getThreadName() {
    return Thread.currentThread().getName();
  }

  /**
   * sleep
   *
   * @param duration 时长
   */
  static void sleepSecond(long duration) {
    sleep(duration * 1000L);
  }

  /**
   * sleep
   *
   * @param duration 时长
   */
  static void sleep(long duration) {
    sleep(duration, TimeUnit.MILLISECONDS);
  }

  /**
   * sleep
   *
   * @param duration 时长
   * @param unit     单位
   */
  static void sleep(long duration, TimeUnit unit) {
    try {
      Thread.sleep(unit.toMillis(duration));
    } catch (InterruptedException e) {
      throw new IllegalStateException(CatchUtils.findRoot(e));
    }
  }

  /**
   * 创建EventLoop
   */
  static EventLoop newCoreLoop(boolean daemon) {
    return newEventLoop(coreSize(), daemon);
  }

  /**
   * 创建EventLoop
   */
  static EventLoop newEventLoop(int corePoolSize, boolean daemon) {
    return newEventLoop(generateNamePrefix(), corePoolSize, daemon);
  }

  /**
   * 创建EventLoop
   */
  static EventLoop newEventLoop(String namePrefix, int corePoolSize, boolean daemon) {
    return new Impl(corePoolSize, newThreadFactory(namePrefix, daemon));
  }


  /**
   * 默认实现：支持 worker 死亡 / 池空转后的自愈（{@link #ensureAlive()}）。
   */
  public class Impl implements EventLoop {

    protected final AtomicReference<ScheduledExecutorService> executorRef = new AtomicReference<>();
    protected final ThreadFactory threadFactory;
    protected final int corePoolSize;

    public Impl(String namePrefix, int corePoolSize) {
      this(namePrefix, corePoolSize, false);
    }

    public Impl(String namePrefix, int corePoolSize, boolean daemon) {
      this(corePoolSize, newThreadFactory(namePrefix, daemon));
    }

    public Impl(int corePoolSize, ThreadFactory threadFactory) {
      this(corePoolSize, threadFactory, Executors.newScheduledThreadPool(corePoolSize, threadFactory));
    }

    public Impl(ScheduledExecutorService executor) {
      this(-1, null, executor);
    }

    protected Impl(int corePoolSize, ThreadFactory threadFactory, ScheduledExecutorService executor) {
      this.corePoolSize = corePoolSize;
      this.threadFactory = threadFactory;
      this.executorRef.set(executor);
      startWatchdogIfNeeded();
    }

    @Override
    public ScheduledExecutorService executor() {
      ensureAlive();
      return executorRef.get();
    }

    /**
     * 探活：线程/池异常时尝试恢复。可在业务侧主动调用。
     *
     * @return true 表示当前可用
     */
    public boolean ensureAlive() {
      ScheduledExecutorService ex = executorRef.get();
      if (ex == null || ex.isShutdown() || ex.isTerminated()) {
        return recover("executor shutdown/terminated");
      }
      if (ex instanceof ThreadPoolExecutor) {
        ThreadPoolExecutor tpe = (ThreadPoolExecutor) ex;
        int core = Math.max(1, tpe.getCorePoolSize());
        if (tpe.getPoolSize() < core) {
          tpe.prestartAllCoreThreads();
        }
        if (tpe.getPoolSize() == 0) {
          return recover("thread pool has no workers");
        }
      }
      return true;
    }

    /**
     * 重建底层线程池。全局池（{@link Global}）默认只尝试 prestart，不替换，以免丢失周期任务。
     */
    protected boolean recover(String reason) {
      if (threadFactory == null || corePoolSize <= 0) {
        ScheduledExecutorService ex = executorRef.get();
        if (ex instanceof ThreadPoolExecutor) {
          ((ThreadPoolExecutor) ex).prestartAllCoreThreads();
          Global.log.error("EventLoop recover: prestart only (no factory), reason={}, poolSize={}",
              reason, ((ThreadPoolExecutor) ex).getPoolSize());
          return ((ThreadPoolExecutor) ex).getPoolSize() > 0;
        }
        Global.log.error("EventLoop recover failed: cannot recreate, reason={}", reason);
        return false;
      }
      synchronized (this) {
        ScheduledExecutorService current = executorRef.get();
        if (current != null && !current.isShutdown() && !current.isTerminated()
            && current instanceof ThreadPoolExecutor
            && ((ThreadPoolExecutor) current).getPoolSize() > 0) {
          return true;
        }
        ScheduledExecutorService neu = newExecutorInstance();
        ScheduledExecutorService old = executorRef.getAndSet(neu);
        shutdownQuietly(old);
        afterRecover(neu);
        Global.log.error("EventLoop recovered, reason={}, corePoolSize={}, class={}",
            reason, corePoolSize, getClass().getSimpleName());
        return true;
      }
    }

    protected ScheduledExecutorService newExecutorInstance() {
      return Executors.newScheduledThreadPool(corePoolSize, threadFactory);
    }

    protected void afterRecover(ScheduledExecutorService neu) {
      // hook for Single 绑定 worker 线程
    }

    protected static void shutdownQuietly(ScheduledExecutorService old) {
      if (old == null) {
        return;
      }
      try {
        old.shutdownNow();
      } catch (Throwable ignore) {
        /* ~ */
      }
    }

  }

  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */

  AtomicInteger ID = new AtomicInteger(1);

  /**
   * 生成线程名前缀
   */
  static String generateNamePrefix() {
    return "loop" + ID.incrementAndGet() + "-worker-";
  }

  /**
   * 全局线程池：禁止 shutdown；worker 丢失时只 prestart，不整体替换（避免周期任务句柄失效）。
   */
  public final class Global extends Impl {

    private Global(int corePoolSize, String suffix, boolean daemon) {
      super(corePoolSize, newThreadFactory("loop-" + ID.getAndIncrement() + suffix, daemon));
      WATCH_LIST.add(this);
      if (!daemon) {
        ShutdownHook.register(() -> {
          try {
            ScheduledExecutorService ex = executorRef.get();
            if (ex != null) {
              ex.shutdown();
            }
          } catch (Throwable ignore) {
            /* ~ */
          }
        });
      }
    }

    @Override
    public void shutdown() {
      throw new UnsupportedOperationException();
    }

    @Override
    public List<Runnable> shutdownNow() {
      throw new UnsupportedOperationException();
    }

    @Override
    protected boolean recover(String reason) {
      ScheduledExecutorService ex = executorRef.get();
      if (ex instanceof ThreadPoolExecutor) {
        ThreadPoolExecutor tpe = (ThreadPoolExecutor) ex;
        tpe.prestartAllCoreThreads();
        Global.log.error("EventLoop.Global recover: prestart only, reason={}, poolSize={}/{}",
            reason, tpe.getPoolSize(), tpe.getCorePoolSize());
        return tpe.getPoolSize() > 0;
      }
      Global.log.error("EventLoop.Global recover failed, reason={}", reason);
      return false;
    }

    static final SingletonSupplier<EventLoop> MAIN_EVENT_LOOP = SingletonSupplier.of(() -> new Global(1, "-main-", false));
    static final SingletonSupplier<EventLoop> MULTI_EVENT_LOOP = SingletonSupplier.of(() -> new Global(coreSize(), "-multi-", true));
    static final SingletonSupplier<EventLoop> SINGLE_EVENT_LOOP = SingletonSupplier.of(() -> new Global(1, "-single-", true));
    static final SingletonSupplier<EventLoop> IO_EVENT_LOOP = SingletonSupplier.of(() -> new Global(64, "-io-", true));

    static final Logger log = LoggerFactory.getLogger(EventLoop.class);

  }

  static final AtomicInteger WATCHDOG_STARTED = new AtomicInteger(0);
  /** 已创建的 Global 池，供看门狗探活（避免 supplier.get 提前初始化未使用的池） */
  static final CopyOnWriteArrayList<Impl> WATCH_LIST = new CopyOnWriteArrayList<>();

  /**
   * 全局看门狗：周期探活已创建的 Global 池，避免长期无提交时池已空转却无人触发 ensureAlive。
   */
  static void startWatchdogIfNeeded() {
    if (!WATCHDOG_STARTED.compareAndSet(0, 1)) {
      return;
    }
    Thread t = new Thread(() -> {
      while (true) {
        try {
          Thread.sleep(10_000L);
          for (Impl impl : WATCH_LIST) {
            try {
              impl.ensureAlive();
            } catch (Throwable e) {
              Global.log.error("EventLoop watchdog ensureAlive error: " + e.getMessage(), e);
            }
          }
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          return;
        } catch (Throwable e) {
          try {
            Global.log.error("EventLoop watchdog error: " + e.getMessage(), e);
          } catch (Throwable ignore) {
            /* ~ */
          }
        }
      }
    }, "eventloop-watchdog");
    t.setDaemon(true);
    t.start();
  }


  /**
   * 多线程事件
   */
  static EventLoop main() {
    return Global.MAIN_EVENT_LOOP.get();
  }

  /**
   * 多线程事件
   */
  static EventLoop multi() {
    return Global.MULTI_EVENT_LOOP.get();
  }

  /**
   * 单线程事件
   */
  static EventLoop single() {
    return Global.SINGLE_EVENT_LOOP.get();
  }

  /**
   * IO事件，128个线程
   */
  static EventLoop io() {
    return Global.IO_EVENT_LOOP.get();
  }

  static IScheduledFuture<?> asyncIO(Runnable task) {
    return asyncIO(task, 0);
  }

  static IScheduledFuture<?> asyncIO(Runnable task, long delay) {
    return asyncIO(task, delay, TimeUnit.MILLISECONDS);
  }

  static IScheduledFuture<?> asyncIO(Runnable task, long delay, TimeUnit unit) {
    return io().schedule(task, delay, unit);
  }

  static IScheduledFuture<?> asyncIOFixedRate(Runnable task, long period) {
    return asyncIOFixedRate(task, period, period);
  }

  static IScheduledFuture<?> asyncIOFixedRate(Runnable task, long initialDelay, long period) {
    return asyncIOFixedRate(task, initialDelay, period, TimeUnit.MILLISECONDS);
  }

  static IScheduledFuture<?> asyncIOFixedRate(Runnable task, long initialDelay, long period, TimeUnit unit) {
    return io().scheduleAtFixedRate(task, initialDelay, period, unit);
  }

  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */
  /* ******************************************************************************************************* */

  /**
   * 创建单线程的EventLoop
   */
  static Single newSingle(boolean daemon) {
    return newSingle(generateNamePrefix(), daemon);
  }

  /**
   * 创建单线程的EventLoop
   */
  static Single newSingle(String namePrefix, boolean daemon) {
    return new Single(namePrefix, daemon);
  }

  /**
   * 创建单线程的EventLoop
   */
  static Single newSingle(ThreadFactory factory) {
    return new Single(factory);
  }

  /**
   * 单线程调度：worker 死亡或池空转时可整体重建（MQTT Binder / 重连 / 设备超时等都依赖此类）。
   */
  public class Single extends Impl {

    final AtomicReference<Thread> threadHolder = new AtomicReference<>();

    public Single(ThreadFactory factory) {
      super(1, factory, Executors.newSingleThreadScheduledExecutor(factory));
      bindWorkerThread();
    }

    public Single(String namePrefix, boolean daemon) {
      this(newThreadFactory(namePrefix, daemon));
    }

    public Thread getThread() {
      return threadHolder.get();
    }

    public boolean isInLoop() {
      return threadHolder.get() == Thread.currentThread();
    }

    @Override
    public boolean ensureAlive() {
      ScheduledExecutorService ex = executorRef.get();
      Thread t = threadHolder.get();
      if (ex != null && !ex.isShutdown() && !ex.isTerminated() && t != null && t.isAlive()) {
        return true;
      }
      // 池可能已自动补了 worker，只是 threadHolder 还指着旧线程：先尝试刷新，避免整池替换丢掉周期任务
      if (ex != null && !ex.isShutdown() && !ex.isTerminated()) {
        try {
          ex.submit(() -> threadHolder.set(Thread.currentThread())).get(2, TimeUnit.SECONDS);
          Thread nt = threadHolder.get();
          if (nt != null && nt.isAlive()) {
            Global.log.error("EventLoop.Single worker refreshed (pool auto-replaced), thread={}", nt.getName());
            return true;
          }
        } catch (Throwable ignore) {
          /* fall through to recover */
        }
      }
      return recover("single worker dead or executor down");
    }

    @Override
    protected ScheduledExecutorService newExecutorInstance() {
      return Executors.newSingleThreadScheduledExecutor(threadFactory);
    }

    @Override
    protected boolean recover(String reason) {
      synchronized (this) {
        ScheduledExecutorService current = executorRef.get();
        Thread t = threadHolder.get();
        if (current != null && !current.isShutdown() && !current.isTerminated()
            && t != null && t.isAlive()) {
          return true;
        }
        if (threadFactory == null) {
          Global.log.error("EventLoop.Single recover failed: no threadFactory, reason={}", reason);
          return false;
        }
        ScheduledExecutorService neu = newExecutorInstance();
        ScheduledExecutorService old = executorRef.getAndSet(neu);
        shutdownQuietly(old);
        threadHolder.set(null);
        try {
          bindWorkerThread();
        } catch (Throwable e) {
          Global.log.error("EventLoop.Single recover bind worker failed, reason=" + reason, e);
          return false;
        }
        Global.log.error("EventLoop.Single recovered, reason={}, thread={}", reason, threadHolder.get());
        return threadHolder.get() != null && threadHolder.get().isAlive();
      }
    }

    @Override
    protected void afterRecover(ScheduledExecutorService neu) {
      bindWorkerThread();
    }

    private void bindWorkerThread() {
      try {
        ScheduledExecutorService ex = executorRef.get();
        ex.submit(() -> threadHolder.set(Thread.currentThread())).get(5, TimeUnit.SECONDS);
      } catch (Throwable e) {
        throw new IllegalStateException("EventLoop.Single bind worker failed", e);
      }
    }

    /**
     * 在同一个线程执行
     */
    public IFuture<?> inLoop(Runnable task) {
      if (isInLoop()) {
        try {
          task.run();
          return IFuture.nothing();
        } catch (Throwable e) {
          Global.log.error(e.getMessage(), e);
          return IFuture.wrapFail(e);
        }
      } else {
        return submit(task);
      }
    }

    /**
     * 在同一个线程执行
     */
    public <V> IFuture<V> inLoop(Callable<V> task) {
      if (isInLoop()) {
        try {
          return IFuture.wrapValue(task.call());
        } catch (Throwable e) {
          return IFuture.wrapFail(e);
        }
      } else {
        return submit(task);
      }
    }

  }

  interface Async {

    EventLoop eventLoop();

    default <T> ScheduledFuture<T> async(Callable<T> task) {
      return async(task, 0, TimeUnit.MILLISECONDS);
    }

    default <T> ScheduledFuture<T> async(Callable<T> task, long delay, TimeUnit unit) {
      return eventLoop().schedule(task, delay, unit);
    }

    default ScheduledFuture<?> async(Runnable task) {
      return async(task, 0, TimeUnit.MILLISECONDS);
    }

    default ScheduledFuture<?> async(Runnable task, long delay, TimeUnit unit) {
      return eventLoop().schedule(task, delay, unit);
    }

    default <T> IFuture<T> submit(Callable<T> task) {
      return eventLoop().submit(task);
    }

    default Future<?> submit(Runnable task) {
      return eventLoop().submit(task);
    }

    default ScheduledFuture<?> asyncAtFixedRate(Runnable command, long period, TimeUnit unit) {
      return asyncAtFixedRate(command, 0, period, unit);
    }

    default ScheduledFuture<?> asyncAtFixedRate(Runnable command, long initialDelay, long period, TimeUnit unit) {
      return eventLoop().scheduleAtFixedRate(command, initialDelay, period, unit);
    }
  }

}
