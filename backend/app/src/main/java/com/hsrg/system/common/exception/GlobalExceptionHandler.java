package com.hsrg.system.common.exception;

import com.hsrg.system.common.result.R;
import com.hsrg.system.common.result.ResultCode;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleBizException(BizException e) {
        log.warn("Business exception: {}", e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return R.fail(ResultCode.VALIDATION_ERROR, message);
    }

    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleBindException(BindException e) {
        String message = e.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return R.fail(ResultCode.VALIDATION_ERROR, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleConstraintViolation(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        return R.fail(ResultCode.VALIDATION_ERROR, message);
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleAuthenticationException(AuthenticationException e) {
        log.warn("Authentication failed: {}", e.getMessage());
        if (e instanceof BadCredentialsException) {
            return R.fail(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
        return R.fail(ResultCode.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleAccessDeniedException(AccessDeniedException e) {
        return R.fail(ResultCode.FORBIDDEN);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        // 从驱动异常里提取最有信息量的那一句（如 NOT NULL / unique 冲突），转成友好提示
        String detail = rootMessage(e);
        log.warn("Data integrity violation: {}", detail);
        String friendly = friendlyIntegrityMessage(detail);
        return R.fail(ResultCode.VALIDATION_ERROR, friendly);
    }

    /** 取最内层的 cause message，通常是数据库给的 ERROR 描述 */
    private String rootMessage(Throwable e) {
        Throwable cur = e;
        String last = e.getMessage();
        while (cur.getCause() != null && cur.getCause() != cur) {
            cur = cur.getCause();
            if (StringUtils.hasText(cur.getMessage())) last = cur.getMessage();
        }
        return last == null ? "" : last;
    }

    /** 把常见的 PG 完整性错误译成中文 */
    private String friendlyIntegrityMessage(String detail) {
        String d = detail == null ? "" : detail;
        // NOT NULL 约束：null value in column "xxx" of relation "yyy" violates not-null constraint
        Matcher nn = Pattern.compile("null value in column \"([^\"]+)\".*?violates not-null", Pattern.DOTALL).matcher(d);
        if (nn.find()) {
            return "字段「" + nn.group(1) + "」不能为空，请填写后重试";
        }
        // 唯一约束
        Matcher uq = Pattern.compile("duplicate key value violates unique constraint \"([^\"]+)\"", Pattern.DOTALL).matcher(d);
        if (uq.find()) {
            return "数据重复，违反了唯一约束（" + uq.group(1) + "），请检查后重试";
        }
        // 外键约束
        if (d.toLowerCase(Locale.ROOT).contains("foreign key constraint")) {
            return "关联数据不存在或仍被引用，请检查关联字段后重试";
        }
        return "数据校验失败：" + (d.length() > 120 ? d.substring(0, 120) : d);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleException(Exception e) {
        log.error("Unhandled exception", e);
        return R.fail(ResultCode.FAIL, "系统异常，请稍后重试");
    }
}
