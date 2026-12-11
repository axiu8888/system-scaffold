package com.hsrg.system.modules.log.controller;

import com.hsrg.system.common.result.R;
import com.hsrg.system.modules.log.service.LogService;
import com.hsrg.spring.aop.web.AopWebPointCut;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@Tag(name = "审计日志", description = "操作日志与登录日志同表存储，按 logType 区分")
@SecurityRequirement(name = "Authorization")
@AopWebPointCut
@RestController
@RequestMapping("/sys/log")
@RequiredArgsConstructor
public class LogController {

    private final LogService logService;

    @Operation(summary = "分页查询审计日志",
            description = "按类型（操作/登录）、关键字（标题、账号、姓名、地址）、业务类型、状态与时间区间筛选；非超管仅可见本机构操作日志与本人登录记录")
    @GetMapping("/list")
    public R<?> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long pageNo,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long pageSize,
            @Parameter(description = "日志类型：oper 操作，login 登录，留空查全部") @RequestParam(required = false) String logType,
            @Parameter(description = "关键字：标题、账号、姓名、请求地址") @RequestParam(required = false) String keyword,
            @Parameter(description = "业务类型") @RequestParam(required = false) String businessType,
            @Parameter(description = "状态：0 成功，1 失败") @RequestParam(required = false) Integer status,
            @Parameter(description = "开始时间 yyyy-MM-dd HH:mm:ss") @RequestParam(required = false) String beginTime,
            @Parameter(description = "结束时间 yyyy-MM-dd HH:mm:ss") @RequestParam(required = false) String endTime) {
        return R.ok(logService.page(pageNo, pageSize, logType, keyword, businessType, status, beginTime, endTime));
    }

    @Operation(summary = "查看审计日志详情", description = "返回完整请求参数、响应结果与异常信息")
    @GetMapping("/{id}")
    public R<?> detail(@Parameter(description = "日志 ID") @PathVariable String id) {
        return R.ok(logService.get(id));
    }

    @Operation(summary = "删除审计日志", description = "按 ID 批量删除，非超管仅能删除可见范围内的记录")
    @DeleteMapping
    public R<?> remove(@Parameter(description = "日志 ID，多个用逗号分隔") @RequestParam String ids) {
        logService.remove(splitIds(ids));
        return R.ok("删除成功", null);
    }

    @Operation(summary = "清空审计日志", description = "清空可见范围内指定类型的日志，不传类型则清空全部")
    @DeleteMapping("/clean")
    public R<?> clean(@Parameter(description = "日志类型：oper 操作，login 登录，留空清空全部") @RequestParam(required = false) String logType) {
        logService.clean(logType);
        return R.ok("已清空", null);
    }

    private List<String> splitIds(String ids) {
        return Arrays.stream(ids.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
