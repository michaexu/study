package com.youlai.boot.platform.file.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文件列表项VO
 *
 * @author youlaitech
 * @since 2025-12-29
 */
@Data
@Schema(description = "文件列表项")
public class FileItemVO {

    @Schema(description = "文件名称（OSS中的key）")
    private String fileName;

    @Schema(description = "文件URL")
    private String fileUrl;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Schema(description = "最后修改时间")
    private LocalDateTime lastModified;

    @Schema(description = "文件类型")
    private String contentType;

}

