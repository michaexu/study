package com.youlai.boot.study.model.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * 批量上传表单对象
 *
 * @author youlaitech
 * @since 2025-12-27
 */
@Getter
@Setter
@Schema(description = "批量上传表单对象")
public class BatchUploadForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "文件目录路径")
    @NotBlank(message = "目录路径不能为空")
    private String directoryPath;

}

