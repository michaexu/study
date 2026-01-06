package com.youlai.boot.platform.file.service;

import com.youlai.boot.platform.file.model.FileInfo;
import com.youlai.boot.platform.file.model.FileItemVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 对象存储服务接口层
 *
 * @author haoxr
 * @since 2022/11/19
 */
public interface FileService {

    /**
     * 上传文件
     * @param file 表单文件对象
     * @return 文件信息
     */
    FileInfo uploadFile(MultipartFile file);

    /**
     * 删除文件
     *
     * @param filePath 文件完整URL
     * @return 删除结果
     */
    boolean deleteFile(String filePath);

    /**
     * 列出文件
     *
     * @param prefix 文件前缀（可选，用于过滤）
     * @return 文件列表
     */
    List<FileItemVO> listFiles(String prefix);

    /**
     * 生成签名URL（用于私有文件的临时访问）
     *
     * @param fileUrl 文件完整URL
     * @param expirationMinutes 过期时间（分钟），默认60分钟
     * @return 带签名的URL
     */
    default String generateSignedUrl(String fileUrl, int expirationMinutes) {
        // 默认实现：如果不是OSS文件，直接返回原URL
        return fileUrl;
    }

}
