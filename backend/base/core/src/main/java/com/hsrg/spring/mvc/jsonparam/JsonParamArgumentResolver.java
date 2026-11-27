package com.hsrg.spring.mvc.jsonparam;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.hsrg.core.CatchUtils;
import com.hsrg.core.IOUtils;
import com.hsrg.core.PlaceHolder;
import com.hsrg.spring.ServletUtils;
import com.hsrg.spring.mvc.CustomHandlerMethodArgumentResolver;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.nio.charset.Charset;
import java.util.Map;

/**
 * JSON参数解析
 */
@Slf4j
public class JsonParamArgumentResolver implements CustomHandlerMethodArgumentResolver {

  public static final String ATTRIBUTE_BODY = "body";
  public static final String ATTRIBUTE_JSON = "json";

  @Override
  public boolean supportsParameter(MethodParameter parameter) {
    return parameter.hasParameterAnnotation(JsonParam.class);
  }

  @Override
  public Object resolveArgument(MethodParameter parameter,
                                ModelAndViewContainer mavContainer,
                                NativeWebRequest webRequest,
                                WebDataBinderFactory binderFactory) throws Exception {
    final JsonParam jp = parameter.getParameterAnnotation(JsonParam.class);
    String name = StringUtils.isNotBlank(jp.value()) ? jp.value() : parameter.getParameterName();
    // 获取请求体
    HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
    try {
      JSONObject json = (JSONObject) request.getAttribute(ATTRIBUTE_JSON);
      if (json == null) {
        if (request.getInputStream().available() > 0) {
          try {
            Charset encoding = Charset.forName(StringUtils.defaultString(request.getCharacterEncoding(), "UTF-8"));
            String body = IOUtils.readAsString(request.getInputStream(), encoding, false);
            request.setAttribute(ATTRIBUTE_BODY, body);
            json = JSON.parseObject(body);
          } catch (Exception e) {
            log.warn(PlaceHolder.fmt("@JsonParam({}) 解析错误: \n{}", name, CatchUtils.getLogStackTrace(e)));
            return null;
          }
        } else {
          final JSONObject jo = new JSONObject();
          ServletUtils.getParameterMap().forEach((k, v) -> {
            if (k.equals(name) && parameter.getParameterType().isArray()) {
              jo.put(k, v);
            } else {
              jo.put(k, v.length == 1 ? v[0] : v);
            }
          });
          json = jo;
        }
        request.setAttribute(ATTRIBUTE_JSON, json);
      }
      return json != null ? resolveParamValue(json, name, parameter.getParameterType()) : null;
    } catch (Throwable e) {
      log.error("解析失败: {}, {}, error -->: {}", name, parameter.getParameterType(), CatchUtils.getLogStackTrace(e));
      return null;
    }
  }

  private Object resolveParamValue(JSONObject json, String name, Class<?> parameterType) {
    Object raw = json.get(name);
    if (raw == null) {
      return null;
    }
    if (JSONObject.class.isAssignableFrom(parameterType)) {
      return parseJsonObjectValue(raw);
    }
    return json.getObject(name, parameterType);
  }

  /**
   * GET 查询参数中的 JSON 对象常以字符串传入，且可能被二次 JSON 编码。
   */
  private JSONObject parseJsonObjectValue(Object raw) {
    if (raw instanceof JSONObject) {
      return (JSONObject) raw;
    }
    if (raw instanceof Map) {
      return new JSONObject((Map<String, Object>) raw);
    }
    if (raw instanceof String) {
      String str = ((String) raw).trim();
      if (StringUtils.isBlank(str)) {
        return null;
      }
      Object parsed = JSON.parse(str);
      while (parsed instanceof String) {
        String inner = ((String) parsed).trim();
        if (StringUtils.isBlank(inner)) {
          return null;
        }
        parsed = JSON.parse(inner);
      }
      if (parsed instanceof JSONObject) {
        return (JSONObject) parsed;
      }
      if (parsed instanceof Map) {
        return new JSONObject((Map<String, Object>) parsed);
      }
      return JSON.parseObject(str);
    }
    return JSON.parseObject(JSON.toJSONString(raw));
  }
}

