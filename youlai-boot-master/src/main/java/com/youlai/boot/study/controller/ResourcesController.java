package com.youlai.boot.study.controller;

import com.youlai.boot.study.service.ResourcesService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.youlai.boot.study.model.form.ResourcesForm;
import com.youlai.boot.study.model.form.BatchUploadForm;
import com.youlai.boot.study.model.query.ResourcesQuery;
import com.youlai.boot.study.model.vo.ResourcesVO;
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
 * 资源前端控制层
 *
 * @author youlaitech
 * @since 2025-12-27 14:09
 */
@Tag(name = "资源接口")
@RestController
@RequestMapping("/api/v1/resources")
@RequiredArgsConstructor
public class ResourcesController  {

    private final ResourcesService resourcesService;

    @Operation(summary = "资源分页列表")
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPerm('study:resources:query')")
    public PageResult<ResourcesVO> getResourcesPage(ResourcesQuery queryParams ) {
        IPage<ResourcesVO> result = resourcesService.getResourcesPage(queryParams);
        return PageResult.success(result);
    }

    @Operation(summary = "新增资源")
    @PostMapping
    @PreAuthorize("@ss.hasPerm('study:resources:add')")
    public Result<Void> saveResources(@RequestBody @Valid ResourcesForm formData ) {
        boolean result = resourcesService.saveResources(formData);
        return Result.judge(result);
    }

    @Operation(summary = "获取资源表单数据")
    @GetMapping("/{id}/form")
    @PreAuthorize("@ss.hasPerm('study:resources:edit')")
    public Result<ResourcesForm> getResourcesForm(
        @Parameter(description = "资源ID") @PathVariable Long id
    ) {
        ResourcesForm formData = resourcesService.getResourcesFormData(id);
        return Result.success(formData);
    }

    @Operation(summary = "修改资源")
    @PutMapping(value = "/{id}")
    @PreAuthorize("@ss.hasPerm('study:resources:edit')")
    public Result<Void> updateResources(
            @Parameter(description = "资源ID") @PathVariable Long id,
            @RequestBody @Validated ResourcesForm formData
    ) {
        boolean result = resourcesService.updateResources(id, formData);
        return Result.judge(result);
    }

    @Operation(summary = "删除资源")
    @DeleteMapping("/{ids}")
    @PreAuthorize("@ss.hasPerm('study:resources:delete')")
    public Result<Void> deleteResourcess(
        @Parameter(description = "资源ID，多个以英文逗号(,)分割") @PathVariable String ids
    ) {
        boolean result = resourcesService.deleteResourcess(ids);
        return Result.judge(result);
    }

    @Operation(summary = "批量上传文件")
    @PostMapping("/batch-upload")
    @PreAuthorize("@ss.hasPerm('study:resources:add')")
    public Result<String> batchUploadFiles(
            @RequestBody @Valid BatchUploadForm form
    ) {
        String result = resourcesService.batchUploadFiles(form.getDirectoryPath());
        return Result.success(result);
    }

    @Operation(summary = "扣除积分并获取资源百度网盘信息")
    @PostMapping("/{resourceId}/deduct-points")
    public Result<com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO> deductPointsAndGetBaiduInfo(
            @Parameter(description = "资源ID") @PathVariable Long resourceId,
            @Parameter(description = "扣除的积分数量") @RequestParam(defaultValue = "100") Integer points
    ) {
        System.out.println("[ResourcesController.deductPointsAndGetBaiduInfo] 开始处理, resourceId: " + resourceId + ", 前端传递的points: " + points);
        try {
            com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO result = resourcesService.deductPointsAndGetBaiduInfo(resourceId, points);
            System.out.println("[ResourcesController.deductPointsAndGetBaiduInfo] Service方法返回结果: " + (result != null ? "非空" : "null"));
            if (result != null) {
                System.out.println("[ResourcesController.deductPointsAndGetBaiduInfo] 扣除积分: " + result.getPointsDeducted() + ", 剩余积分: " + result.getRemainingPoints());
            } else {
                System.err.println("[ResourcesController.deductPointsAndGetBaiduInfo] ⚠️ Service方法返回了null！");
            }
            return Result.success(result);
        } catch (Exception e) {
            System.err.println("[ResourcesController.deductPointsAndGetBaiduInfo] ❌ 发生异常: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Operation(summary = "扣除积分并获取资源下载信息（直接下载资源）")
    @PostMapping("/{resourceId}/download")
    public Result<com.youlai.boot.study.model.vo.ResourceDownloadInfoVO> deductPointsAndGetDownloadInfo(
            @Parameter(description = "资源ID") @PathVariable Long resourceId,
            @Parameter(description = "扣除的积分数量") @RequestParam(defaultValue = "0") Integer points
    ) {
        System.out.println("[ResourcesController.deductPointsAndGetDownloadInfo] 开始处理, resourceId: " + resourceId + ", 前端传递的points: " + points);
        try {
            com.youlai.boot.study.model.vo.ResourceDownloadInfoVO result = resourcesService.deductPointsAndGetDownloadInfo(resourceId, points);
            System.out.println("[ResourcesController.deductPointsAndGetDownloadInfo] Service方法返回结果: " + (result != null ? "非空" : "null"));
            if (result != null) {
                System.out.println("[ResourcesController.deductPointsAndGetDownloadInfo] 扣除积分: " + result.getPointsDeducted() + ", 剩余积分: " + result.getRemainingPoints());
            } else {
                System.err.println("[ResourcesController.deductPointsAndGetDownloadInfo] ⚠️ Service方法返回了null！");
            }
            return Result.success(result);
        } catch (Exception e) {
            System.err.println("[ResourcesController.deductPointsAndGetDownloadInfo] ❌ 发生异常: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}
