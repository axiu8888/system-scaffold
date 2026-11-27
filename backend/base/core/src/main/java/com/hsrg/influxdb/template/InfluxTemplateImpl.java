package com.hsrg.influxdb.template;

import com.hsrg.influxdb.InfluxApi;
import com.hsrg.influxdb.InfluxApiFactory;
import com.hsrg.influxdb.InfluxException;
import com.hsrg.influxdb.InfluxOptions;
import com.hsrg.influxdb.convert.PointConverterFactory;
import com.hsrg.influxdb.dto.QueryResult;
import com.hsrg.influxdb.msgpack.MessagePackTraverser;
import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import io.reactivex.BackpressureStrategy;
import io.reactivex.Flowable;
import io.reactivex.FlowableEmitter;
import okhttp3.ResponseBody;
import okio.BufferedSource;
import retrofit2.Response;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

/**
 * InfluxDB 模板
 *
 * @author DINGXIUAN
 */
public class InfluxTemplateImpl implements InfluxTemplate {

  public static InfluxTemplateImpl create(InfluxOptions options,
                                          InfluxApiFactory factory,
                                          PointConverterFactory converterFactory) {
    InfluxTemplateImpl template = new InfluxTemplateImpl();
    template.setConverterFactory(converterFactory);
    template.setOptions(options);
    template.setApi(factory.create(options));
    Moshi moshi = new Moshi.Builder().build();
    template.setJsonAdapter(moshi.adapter(QueryResult.class));
    return template;
  }

  private InfluxOptions options;
  private InfluxApi api;
  private PointConverterFactory converterFactory = PointConverterFactory.get();
  private JsonAdapter<QueryResult> jsonAdapter;

  public InfluxTemplateImpl() {
  }

  @Override
  public InfluxApi getApi() {
    return api;
  }

  public void setApi(InfluxApi api) {
    this.api = api;
  }

  @Override
  public InfluxOptions getOptions() {
    return options;
  }

  public void setOptions(InfluxOptions options) {
    this.options = options;
  }

  @Override
  public PointConverterFactory getConverterFactory() {
    return converterFactory;
  }

  public void setConverterFactory(PointConverterFactory converterFactory) {
    this.converterFactory = converterFactory;
  }

  public JsonAdapter<QueryResult> getJsonAdapter() {
    return jsonAdapter;
  }

  public void setJsonAdapter(JsonAdapter<QueryResult> jsonAdapter) {
    this.jsonAdapter = jsonAdapter;
  }

  @Override
  public Flowable<QueryResult> query(String db, String query, int chunkSize, String params, String epoch) {
    if (epoch == null || epoch.isEmpty()) {
      return execute(getApi().query(db, query, chunkSize, params));
    }
    return execute(getApi().query(db, epoch, query, chunkSize, params));
  }

  @Override
  public QueryResult postQuery(String query) {
    query = decodeQuery(query);
    return execute(getApi().postQuery(encodeQuery(query)), r -> r);
  }

  @Override
  public QueryResult postQuery(String db, String query, String epoch) {
    query = decodeQuery(query);
    String encoded = encodeQuery(query);
    if (epoch == null || epoch.isEmpty()) {
      return execute(getApi().postQuery(db, encoded), r -> r);
    }
    // 四参重载：params 传 null（与三参 epoch 版会和 postQuery(db,query,params) 签名冲突）
    return execute(getApi().postQuery(db, epoch, encoded, null), r -> r);
  }

  protected Flowable<QueryResult> execute(Flowable<Response<ResponseBody>> query) {
    return query.flatMap(response -> Flowable.create(emitter -> {
      if (getOptions().getResponseFormat() == InfluxApi.ResponseFormat.MSGPACK) {
        adaptMsgPack(response, emitter);
      } else {
        adaptJson(response, emitter);
      }
    }, BackpressureStrategy.BUFFER));
  }

  protected void adaptJson(Response<ResponseBody> response, FlowableEmitter<QueryResult> emitter) throws IOException {
    if (response.isSuccessful()) {
      JsonAdapter<QueryResult> adapter = getJsonAdapter();
      try (final ResponseBody chunkedBody = response.body();
           final BufferedSource source = chunkedBody.source();) {
        for (;;) {
          QueryResult result = adapter.fromJson(source);
          if (result != null) {
            emitter.onNext(result);
          }
        }
      } catch (EOFException ignored) {
      } catch (IOException e) {
        emitter.tryOnError(e);
      } finally {
        emitter.onComplete();
      }
    } else {
      // REVIEW: must be handled consistently with IOException.
      ResponseBody errorBody = response.errorBody();
      if (errorBody != null) {
        emitter.tryOnError(new InfluxException(errorBody.string()));
      }
      emitter.onComplete();
    }
  }

  protected void adaptMsgPack(Response<ResponseBody> response, FlowableEmitter<QueryResult> emitter) throws IOException {
    try {
      if (response.isSuccessful()) {
        MessagePackTraverser traverser = new MessagePackTraverser();
        try (final ResponseBody chunkedBody = response.body();
             final InputStream is = chunkedBody.byteStream();) {
          for (QueryResult result : traverser.traverse(is)) {
            emitter.onNext(result);
          }
        } catch (IOException e) {
          emitter.tryOnError(e);
        }
      } else {
        // REVIEW: must be handled consistently with IOException.
        ResponseBody errorBody = response.errorBody();
        if (errorBody != null) {
          emitter.tryOnError(new InfluxException(errorBody.string()));
        }
      }
    } finally {
      emitter.onComplete();
    }
  }

  protected <V> V execute(Flowable<QueryResult> o, Function<QueryResult, V> mapped) {
    AtomicReference<V> ref = new AtomicReference<>();
    CountDownLatch latch = new CountDownLatch(1);
    o.subscribe(SimpleSubscriber.create(result -> {
      try {
        ref.set(mapped.apply(result));
      } finally {
        latch.countDown();
      }
    }, e -> {
      try {
        QueryResult qr = new QueryResult();
        qr.setError(e.getMessage());
        ref.set(mapped.apply(qr));
      } finally {
        latch.countDown();
      }
    }));
    try {
      latch.await();
    } catch (Exception ignored) { /* ^_^ */ }
    return ref.get();
  }

}
