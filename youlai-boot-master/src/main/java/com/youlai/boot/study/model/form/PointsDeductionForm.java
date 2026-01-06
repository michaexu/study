package com.youlai.boot.study.model.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 积分扣除表单
 *
 * @author youlaitech
 * @since 2025-12-30
 */
@Schema(description = "积分扣除表单")
@Data
public class PointsDeductionForm {

    @Schema(description = "资源ID")
    @NotNull(message = "资源ID不能为空")
    private Long resourceId;

    @Schema(description = "扣除积分数量")
    @NotNull(message = "积分数量不能为空")
    @Min(value = 1, message = "积分数量必须大于0")
    private Integer points;
}

