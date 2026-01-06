package com.youlai.boot.study.controller;

import com.youlai.boot.study.service.WishLikesService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.youlai.boot.study.model.form.WishLikesForm;
import com.youlai.boot.study.model.query.WishLikesQuery;
import com.youlai.boot.study.model.vo.WishLikesVO;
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
 * 愿望点赞前端控制层
 *
 * @author youlaitech
 * @since 2025-12-27 15:50
 */
@Tag(name = "愿望点赞接口")
@RestController
@RequestMapping("/api/v1/wish-likes")
@RequiredArgsConstructor
public class WishLikesController  {

    private final WishLikesService wishLikesService;

    @Operation(summary = "愿望点赞分页列表")
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPerm('study:wish-likes:query')")
    public PageResult<WishLikesVO> getWishLikesPage(WishLikesQuery queryParams ) {
        IPage<WishLikesVO> result = wishLikesService.getWishLikesPage(queryParams);
        return PageResult.success(result);
    }

    @Operation(summary = "新增愿望点赞")
    @PostMapping
    @PreAuthorize("@ss.hasPerm('study:wish-likes:add')")
    public Result<Void> saveWishLikes(@RequestBody @Valid WishLikesForm formData ) {
        boolean result = wishLikesService.saveWishLikes(formData);
        return Result.judge(result);
    }

    @Operation(summary = "获取愿望点赞表单数据")
    @GetMapping("/{id}/form")
    @PreAuthorize("@ss.hasPerm('study:wish-likes:edit')")
    public Result<WishLikesForm> getWishLikesForm(
        @Parameter(description = "愿望点赞ID") @PathVariable Long id
    ) {
        WishLikesForm formData = wishLikesService.getWishLikesFormData(id);
        return Result.success(formData);
    }

    @Operation(summary = "修改愿望点赞")
    @PutMapping(value = "/{id}")
    @PreAuthorize("@ss.hasPerm('study:wish-likes:edit')")
    public Result<Void> updateWishLikes(
            @Parameter(description = "愿望点赞ID") @PathVariable Long id,
            @RequestBody @Validated WishLikesForm formData
    ) {
        boolean result = wishLikesService.updateWishLikes(id, formData);
        return Result.judge(result);
    }

    @Operation(summary = "删除愿望点赞")
    @DeleteMapping("/{ids}")
    @PreAuthorize("@ss.hasPerm('study:wish-likes:delete')")
    public Result<Void> deleteWishLikess(
        @Parameter(description = "愿望点赞ID，多个以英文逗号(,)分割") @PathVariable String ids
    ) {
        boolean result = wishLikesService.deleteWishLikess(ids);
        return Result.judge(result);
    }
}
