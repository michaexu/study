package com.youlai.boot.platform.file.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.OSSObjectSummary;
import com.aliyun.oss.model.PutObjectRequest;
import java.net.URL;
import java.util.Date;
import java.util.Calendar;
import com.youlai.boot.platform.file.service.FileService;
import com.youlai.boot.platform.file.model.FileInfo;
import com.youlai.boot.platform.file.model.FileItemVO;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import com.aliyun.oss.model.ObjectListing;

/**
 * Aliyun 对象存储服务类
 *
 * @author haoxr
 * @since 2.3.0
 */
@Slf4j
@Component
@ConditionalOnProperty(value = "oss.type", havingValue = "aliyun")
@ConfigurationProperties(prefix = "oss.aliyun")
@RequiredArgsConstructor
@Data
public class AliyunFileService implements FileService {
    /**
     * 服务Endpoint
     */
    private String endpoint;
    /**
     * 访问凭据
     */
    private String accessKeyId;
    /**
     * 凭据密钥
     */
    private String accessKeySecret;
    /**
     * 存储桶名称
     */
    private String bucketName;
    /**
     * 自定义域名（可选）：配置后，文件 URL 会使用该域名格式
     */
    private String customDomain;

    private OSS aliyunOssClient;

    @PostConstruct
    public void init() {
        Assert.notBlank(endpoint, "阿里云OSS endpoint不能为空");
        Assert.notBlank(accessKeyId, "阿里云OSS accessKeyId不能为空");
        Assert.notBlank(accessKeySecret, "阿里云OSS accessKeySecret不能为空");
        Assert.notBlank(bucketName, "阿里云OSS bucketName不能为空");
        
        aliyunOssClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        log.info("阿里云OSS客户端初始化成功，Bucket: {}", bucketName);
    }

    @PreDestroy
    public void destroy() {
        if (aliyunOssClient != null) {
            aliyunOssClient.shutdown();
            log.info("阿里云OSS客户端已关闭");
        }
    }

    @Override
    @SneakyThrows
    public FileInfo uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }

        // 获取文件名称
        String originalFilename = file.getOriginalFilename();
        if (StrUtil.isBlank(originalFilename)) {
            throw new RuntimeException("文件名不能为空");
        }

        // 生成文件名(日期文件夹)
        String suffix = FileUtil.getSuffix(originalFilename);
        String uuid = IdUtil.simpleUUID();
        String fileName = DateUtil.format(LocalDateTime.now(), "yyyyMMdd") + "/" + uuid + "." + suffix;
        
        //  try-with-resource 语法糖自动释放流
        try (InputStream inputStream = file.getInputStream()) {
            // 设置上传文件的元信息，例如Content-Type
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(file.getContentType());
            metadata.setContentLength(file.getSize());
            
            // 创建PutObjectRequest对象，指定Bucket名称、对象名称和输入流
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, fileName, inputStream, metadata);
            // 上传文件
            aliyunOssClient.putObject(putObjectRequest);
            
            log.info("文件上传成功: {}", fileName);
        } catch (Exception e) {
            log.error("文件上传失败: {}", originalFilename, e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
        
        // 获取文件访问路径
        String fileUrl;
        if (StrUtil.isNotBlank(customDomain)) {
            // 使用自定义域名
            fileUrl = customDomain.endsWith("/") 
                ? customDomain + fileName 
                : customDomain + "/" + fileName;
        } else {
            // 使用默认OSS域名格式: https://bucket-name.endpoint/file-name
            fileUrl = "https://" + bucketName + "." + endpoint + "/" + fileName;
        }
        
        FileInfo fileInfo = new FileInfo();
        fileInfo.setName(originalFilename);
        fileInfo.setUrl(fileUrl);
        return fileInfo;
    }

    @Override
    public boolean deleteFile(String filePath) {
        Assert.notBlank(filePath, "删除文件路径不能为空");
        
        try {
            String fileName;
            if (StrUtil.isNotBlank(customDomain) && filePath.startsWith(customDomain)) {
                // 使用自定义域名的情况
                fileName = filePath.substring(customDomain.length());
                if (fileName.startsWith("/")) {
                    fileName = fileName.substring(1);
                }
            } else {
                // 使用默认OSS域名格式的情况
                String fileHost = "https://" + bucketName + "." + endpoint;
                if (filePath.startsWith(fileHost)) {
                    fileName = filePath.substring(fileHost.length() + 1); // +1 是/占一个字符
                } else {
                    // 如果路径不包含域名，直接使用路径作为文件名
                    fileName = filePath.startsWith("/") ? filePath.substring(1) : filePath;
                }
            }
            
            aliyunOssClient.deleteObject(bucketName, fileName);
            log.info("文件删除成功: {}", fileName);
            return true;
        } catch (Exception e) {
            log.error("文件删除失败: {}", filePath, e);
            return false;
        }
    }

    @Override
    public List<FileItemVO> listFiles(String prefix) {
        List<FileItemVO> fileList = new ArrayList<>();
        try {
            ObjectListing objectListing = aliyunOssClient.listObjects(bucketName, prefix);
            List<OSSObjectSummary> objectSummaries = objectListing.getObjectSummaries();
            
            for (OSSObjectSummary objectSummary : objectSummaries) {
                FileItemVO fileItem = new FileItemVO();
                fileItem.setFileName(objectSummary.getKey());
                fileItem.setFileSize(objectSummary.getSize());
                fileItem.setLastModified(
                    LocalDateTime.ofInstant(
                        objectSummary.getLastModified().toInstant(),
                        ZoneId.systemDefault()
                    )
                );
                
                // 构建文件URL
                String fileUrl;
                if (StrUtil.isNotBlank(customDomain)) {
                    fileUrl = customDomain.endsWith("/") 
                        ? customDomain + objectSummary.getKey() 
                        : customDomain + "/" + objectSummary.getKey();
                } else {
                    fileUrl = "https://" + bucketName + "." + endpoint + "/" + objectSummary.getKey();
                }
                fileItem.setFileUrl(fileUrl);
                
                // 获取Content-Type
                try {
                    ObjectMetadata metadata = aliyunOssClient.getObjectMetadata(bucketName, objectSummary.getKey());
                    fileItem.setContentType(metadata.getContentType());
                } catch (Exception e) {
                    log.warn("获取文件元数据失败: {}", objectSummary.getKey(), e);
                }
                
                fileList.add(fileItem);
            }
            
            log.info("列出文件成功，共{}个文件", fileList.size());
        } catch (Exception e) {
            log.error("列出文件失败", e);
            throw new RuntimeException("列出文件失败: " + e.getMessage());
        }
        return fileList;
    }

    /**
     * 生成OSS文件的签名URL（用于私有文件的临时访问）
     *
     * @param fileUrl 文件完整URL
     * @param expirationMinutes 过期时间（分钟），默认60分钟
     * @return 带签名的URL
     */
    @Override
    public String generateSignedUrl(String fileUrl, int expirationMinutes) {
        if (StrUtil.isBlank(fileUrl)) {
            return fileUrl;
        }

        // 检查是否是OSS URL
        boolean isOssUrl = fileUrl.contains("oss-cn-") || fileUrl.contains("aliyuncs.com");
        if (!isOssUrl) {
            log.debug("非OSS URL，直接返回原URL: {}", fileUrl);
            return fileUrl;
        }

        try {
            // 从URL中提取文件名（object key）
            String fileName;
            if (StrUtil.isNotBlank(customDomain) && fileUrl.startsWith(customDomain)) {
                // 使用自定义域名的情况
                fileName = fileUrl.substring(customDomain.length());
                if (fileName.startsWith("/")) {
                    fileName = fileName.substring(1);
                }
            } else {
                // 使用默认OSS域名格式的情况: https://bucket-name.endpoint/file-name
                String fileHost = "https://" + bucketName + "." + endpoint;
                if (fileUrl.startsWith(fileHost)) {
                    fileName = fileUrl.substring(fileHost.length() + 1); // +1 是/占一个字符
                } else {
                    // 如果URL格式不标准，尝试从URL中提取路径部分
                    int lastSlashIndex = fileUrl.lastIndexOf('/');
                    if (lastSlashIndex >= 0 && lastSlashIndex < fileUrl.length() - 1) {
                        fileName = fileUrl.substring(lastSlashIndex + 1);
                        // 如果包含查询参数，需要去掉
                        int queryIndex = fileName.indexOf('?');
                        if (queryIndex > 0) {
                            fileName = fileName.substring(0, queryIndex);
                        }
                    } else {
                        log.warn("无法从URL中提取文件名: {}", fileUrl);
                        return fileUrl;
                    }
                }
            }

            // 计算过期时间
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.MINUTE, expirationMinutes);
            Date expiration = calendar.getTime();

            // 生成预签名URL
            URL signedUrl = aliyunOssClient.generatePresignedUrl(bucketName, fileName, expiration);
            String signedUrlString = signedUrl.toString();
            
            log.info("生成OSS签名URL成功: 原URL={}, 签名URL={}, 过期时间={}分钟", 
                    fileUrl, signedUrlString, expirationMinutes);
            
            return signedUrlString;
        } catch (Exception e) {
            log.error("生成OSS签名URL失败: {}", fileUrl, e);
            // 如果生成签名失败，返回原URL（可能会失败，但至少不会导致整个流程中断）
            return fileUrl;
        }
    }
}
