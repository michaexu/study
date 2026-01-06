package com.youlai.boot.study.controller;

import com.youlai.boot.study.service.WishesService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.youlai.boot.study.model.form.WishesForm;
import com.youlai.boot.study.model.query.WishesQuery;
import com.youlai.boot.study.model.vo.WishesVO;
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
 * 愿望前端控制层
 *
 * @author youlaitech
 * @since 2025-12-27 15:49
 */
@Tag(name = "愿望接口")
@RestController
@RequestMapping("/api/v1/wishes")
@RequiredArgsConstructor
public class WishesController  {

    private final WishesService wishesService;

    @Operation(summary = "愿望分页列表")
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPerm('study:wishes:query')")
    public PageResult<WishesVO> getWishesPage(WishesQuery queryParams ) {
        IPage<WishesVO> result = wishesService.getWishesPage(queryParams);
        return PageResult.success(result);
    }

    @Operation(summary = "新增愿望")
    @PostMapping
    @PreAuthorize("@ss.hasPerm('study:wishes:add')")
    public Result<Void> saveWishes(@RequestBody @Valid WishesForm formData ) {
        boolean result = wishesService.saveWishes(formData);
        return Result.judge(result);
    }

    @Operation(summary = "获取愿望表单数据")
    @GetMapping("/{id}/form")
    @PreAuthorize("@ss.hasPerm('study:wishes:edit')")
    public Result<WishesForm> getWishesForm(
        @Parameter(description = "愿望ID") @PathVariable Long id
    ) {
        WishesForm formData = wishesService.getWishesFormData(id);
        return Result.success(formData);
    }

    @Operation(summary = "修改愿望")
    @PutMapping(value = "/{id}")
    @PreAuthorize("@ss.hasPerm('study:wishes:edit')")
    public Result<Void> updateWishes(
            @Parameter(description = "愿望ID") @PathVariable Long id,
            @RequestBody @Validated WishesForm formData
    ) {
        boolean result = wishesService.updateWishes(id, formData);
        return Result.judge(result);
    }

    @Operation(summary = "删除愿望")
    @DeleteMapping("/{ids}")
    @PreAuthorize("@ss.hasPerm('study:wishes:delete')")
    public Result<Void> deleteWishess(
        @Parameter(description = "愿望ID，多个以英文逗号(,)分割") @PathVariable String ids
    ) {
        boolean result = wishesService.deleteWishess(ids);
        return Result.judge(result);
    }
}
