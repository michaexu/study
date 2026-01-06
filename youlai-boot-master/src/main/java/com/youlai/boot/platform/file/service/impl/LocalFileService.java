package com.youlai.boot.platform.file.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.youlai.boot.platform.file.model.FileInfo;
import com.youlai.boot.platform.file.model.FileItemVO;
import com.youlai.boot.platform.file.service.FileService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * 本地存储服务类
 *
 * @author Theo
 * @since 2024-12-09 17:11
 */
@Data
@Slf4j
@Component
@ConditionalOnProperty(value = "oss.type", havingValue = "local")
@ConfigurationProperties(prefix = "oss.local")
@RequiredArgsConstructor
public class LocalFileService implements FileService {

    @Value("${oss.local.storage-path}")
    private String storagePath;

    /**
     * 上传文件方法
     *
     * @param file 表单文件对象
     * @return 文件信息
     */
    @Override
    public FileInfo uploadFile(MultipartFile file) {
        // 获取文件名
        String originalFilename = file.getOriginalFilename();
        // 获取文件后缀
        String suffix = FileUtil.getSuffix(originalFilename);
        // 生成uuid
        String fileName = IdUtil.simpleUUID()+ "." + suffix;;
        // 生成文件名(日期文件夹)
        String folder = DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATE_PATTERN);
        String filePrefix = storagePath.endsWith(File.separator) ? storagePath : storagePath + File.separator;
        //  try-with-resource 语法糖自动释放流
        try (InputStream inputStream = file.getInputStream()) {
            // 上传文件
            FileUtil.writeFromStream(inputStream, filePrefix + folder + File.separator + fileName);
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败");
        }
        // 获取文件访问路径，因为这里是本地存储，所以直接返回文件的相对路径，需要前端自行处理访问前缀
        String fileUrl = File.separator + folder + File.separator + fileName;
        FileInfo fileInfo = new FileInfo();
        fileInfo.setName(originalFilename);
        fileInfo.setUrl(fileUrl);
        return fileInfo;
    }


    /**
     * 删除文件
     * @param filePath 文件完整URL
     * @return 是否删除成功
     */
    @Override
    public boolean deleteFile(String filePath) {
        //判断文件是否为空
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }
        // 判断filepath是否为文件夹
        if (FileUtil.isDirectory(storagePath + filePath)) {
            // 禁止删除文件夹
            return false;
        }
        // 删除文件
        return FileUtil.del(storagePath + filePath);
    }

    @Override
    public List<FileItemVO> listFiles(String prefix) {
        List<FileItemVO> fileList = new ArrayList<>();
        try {
            Path basePath = Paths.get(storagePath);
            Path searchPath = prefix != null && !prefix.isEmpty() 
                ? basePath.resolve(prefix) 
                : basePath;
            
            if (!Files.exists(searchPath) || !Files.isDirectory(searchPath)) {
                log.warn("目录不存在: {}", searchPath);
                return fileList;
            }
            
            try (Stream<Path> paths = Files.walk(searchPath)) {
                paths.filter(Files::isRegularFile)
                    .forEach(filePath -> {
                        try {
                            FileItemVO fileItem = new FileItemVO();
                            String relativePath = basePath.relativize(filePath).toString().replace(File.separator, "/");
                            fileItem.setFileName(relativePath);
                            fileItem.setFileSize(Files.size(filePath));
                            fileItem.setLastModified(
                                LocalDateTime.ofInstant(
                                    Files.getLastModifiedTime(filePath).toInstant(),
                                    ZoneId.systemDefault()
                                )
                            );
                            
                            // 构建文件URL（相对路径）
                            String fileUrl = "/" + relativePath;
                            fileItem.setFileUrl(fileUrl);
                            
                            // 获取Content-Type
                            String contentType = Files.probeContentType(filePath);
                            fileItem.setContentType(contentType);
                            
                            fileList.add(fileItem);
                        } catch (Exception e) {
                            log.warn("处理文件失败: {}", filePath, e);
                        }
                    });
            }
            
            log.info("列出文件成功，共{}个文件", fileList.size());
        } catch (Exception e) {
            log.error("列出文件失败", e);
            throw new RuntimeException("列出文件失败: " + e.getMessage());
        }
        return fileList;
    }
}
