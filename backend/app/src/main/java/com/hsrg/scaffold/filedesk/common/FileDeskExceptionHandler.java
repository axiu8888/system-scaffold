package com.hsrg.scaffold.filedesk.common;

import com.hsrg.scaffold.common.exception.BizException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 网盘页面按 {code, message, data} 判断成败，code 为 0 才算成功。
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = "com.hsrg.scaffold.filedesk")
public class FileDeskExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ApiResponse<Void> handleBiz(BizException e) {
        int code = e.getCode() == 0 ? 1 : e.getCode();
        return ApiResponse.fail(code, e.getMessage());
    }
}
