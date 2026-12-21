package com.hsrg.system.filedesk.common;

import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.common.result.R;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 网盘模块的异常处理：统一返回 R（success/code/message/result），与主系统响应格式一致。
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = "com.hsrg.system.filedesk")
public class FileDeskExceptionHandler {

    @ExceptionHandler(BizException.class)
    public R<Void> handleBiz(BizException e) {
        int code = e.getCode() == 0 ? 1 : e.getCode();
        return R.fail(code, e.getMessage());
    }
}
