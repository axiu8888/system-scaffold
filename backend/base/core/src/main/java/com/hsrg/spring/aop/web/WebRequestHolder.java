package com.hsrg.spring.aop.web;

import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public interface WebRequestHolder {

  @Nullable
  default ServletRequestAttributes getRequestAttributes() {
    return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes());
  }

  @Nullable
  default HttpServletRequest getRequest() {
    ServletRequestAttributes attrs = getRequestAttributes();
    return attrs != null ? attrs.getRequest() : null;
  }

  @Nullable
  default HttpServletResponse getResponse() {
    ServletRequestAttributes attrs = getRequestAttributes();
    return attrs != null ? attrs.getResponse() : null;
  }

}
