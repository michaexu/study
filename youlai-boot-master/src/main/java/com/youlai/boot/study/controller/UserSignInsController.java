package com.youlai.boot.study.controller;

import com.youlai.boot.security.util.SecurityUtils;
import com.youlai.boot.study.service.UserSignInsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.youlai.boot.study.model.form.UserSignInsForm;
import com.youlai.boot.study.model.query.UserSignInsQuery;
import com.youlai.boot.study.model.vo.UserSignInsVO;
import com.youlai.boot.study.model.vo.UserSignInStatusVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.youlai.boot.core.web.PageResult;
import com.youlai.boot.core.web.Result;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

/**
 * 用户签到记录前端控制层
 *
 * @author youlaitech
 * @since 2025-12-27 19:55
 */
@Tag(name = "用户签到记录接口")
@RestController
@RequestMapping("/api/v1/user-sign-ins")
@RequiredArgsConstructor
public class UserSignInsController  {

    private final UserSignInsService userSignInsService;

    @Operation(summary = "用户签到记录分页列表")
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPerm('study:user-sign-ins:query')")
    public PageResult<UserSignInsVO> getUserSignInsPage(UserSignInsQuery queryParams ) {
        IPage<UserSignInsVO> result = userSignInsService.getUserSignInsPage(queryParams);
        return PageResult.success(result);
    }

    @Operation(summary = "获取签到状态")
    @GetMapping("/status")
    public Result<UserSignInStatusVO> getSignInStatus() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return Result.failed("用户未登录");
        }
        UserSignInStatusVO status = userSignInsService.getSignInStatus(userId);
        return Result.success(status);
    }

    @Operation(summary = "执行签到")
    @PostMapping
    public Result<UserSignInsVO> signIn() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return Result.failed("用户未登录");
        }
        UserSignInsVO signIn = userSignInsService.signIn(userId);
        return Result.success(signIn);
    }

    @Operation(summary = "新增用户签到记录（管理员接口）")
    @PostMapping("/admin")
    @PreAuthorize("@ss.hasPerm('study:user-sign-ins:add')")
    public Result<Void> saveUserSignIns(@RequestBody @Valid UserSignInsForm formData ) {
        boolean result = userSignInsService.saveUserSignIns(formData);
        return Result.judge(result);
    }

    @Operation(summary = "获取用户签到记录表单数据")
    @GetMapping("/{id}/form")
    @PreAuthorize("@ss.hasPerm('study:user-sign-ins:edit')")
    public Result<UserSignInsForm> getUserSignInsForm(
        @Parameter(description = "用户签到记录ID") @PathVariable Long id
    ) {
        UserSignInsForm formData = userSignInsService.getUserSignInsFormData(id);
        return Result.success(formData);
    }

    @Operation(summary = "修改用户签到记录")
    @PutMapping(value = "/{id}")
    @PreAuthorize("@ss.hasPerm('study:user-sign-ins:edit')")
    public Result<Void> updateUserSignIns(
            @Parameter(description = "用户签到记录ID") @PathVariable Long id,
            @RequestBody @Validated UserSignInsForm formData
    ) {
        boolean result = userSignInsService.updateUserSignIns(id, formData);
        return Result.judge(result);
    }

    @Operation(summary = "删除用户签到记录")
    @DeleteMapping("/{ids}")
    @PreAuthorize("@ss.hasPerm('study:user-sign-ins:delete')")
    public Result<Void> deleteUserSignInss(
        @Parameter(description = "用户签到记录ID，多个以英文逗号(,)分割") @PathVariable String ids
    ) {
        boolean result = userSignInsService.deleteUserSignInss(ids);
        return Result.judge(result);
    }
}
