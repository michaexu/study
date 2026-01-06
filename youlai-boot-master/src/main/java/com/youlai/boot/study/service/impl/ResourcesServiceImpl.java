package com.youlai.boot.study.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.study.mapper.ResourcesMapper;
import com.youlai.boot.study.service.ResourcesService;
import com.youlai.boot.study.service.UserPurchaseHistoryService;
import com.youlai.boot.study.model.entity.Resources;
import com.youlai.boot.study.model.form.ResourcesForm;
import com.youlai.boot.study.model.query.ResourcesQuery;
import com.youlai.boot.study.model.vo.ResourcesVO;
import com.youlai.boot.study.model.vo.UserPurchaseHistoryVO;
import com.youlai.boot.study.converter.ResourcesConverter;
import com.youlai.boot.platform.file.service.FileService;
import com.youlai.boot.platform.file.model.FileInfo;
import com.youlai.boot.security.util.SecurityUtils;
import com.youlai.boot.study.config.FilenameMappingConfig;
import com.youlai.boot.system.service.UserService;
import com.youlai.boot.system.model.entity.User;
import com.youlai.boot.core.exception.BusinessException;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;

/**
 * 资源服务实现类
 *
 * @author youlaitech
 * @since 2025-12-27 14:09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResourcesServiceImpl extends ServiceImpl<ResourcesMapper, Resources> implements ResourcesService {

    private final ResourcesConverter resourcesConverter;
    private final FileService fileService;
    private final FilenameMappingConfig filenameMappingConfig;
    private final UserService userService;
    private final UserPurchaseHistoryService userPurchaseHistoryService;

    /**
    * 获取资源分页列表
    *
    * @param queryParams 查询参数
    * @return {@link IPage<ResourcesVO>} 资源分页列表
    */
    @Override
    public IPage<ResourcesVO> getResourcesPage(ResourcesQuery queryParams) {
        Page<ResourcesVO> pageVO = this.baseMapper.getResourcesPage(
                new Page<>(queryParams.getPageNum(), queryParams.getPageSize()),
                queryParams
        );
        return pageVO;
    }
    
    /**
     * 获取资源表单数据
     *
     * @param id 资源ID
     * @return 资源表单数据
     */
    @Override
    public ResourcesForm getResourcesFormData(Long id) {
        Resources entity = this.getById(id);
        return resourcesConverter.toForm(entity);
    }
    
    /**
     * 新增资源
     *
     * @param formData 资源表单对象
     * @return 是否新增成功
     */
    @Override
    public boolean saveResources(ResourcesForm formData) {
        Resources entity = resourcesConverter.toEntity(formData);
        return this.save(entity);
    }
    
    /**
     * 更新资源
     *
     * @param id   资源ID
     * @param formData 资源表单对象
     * @return 是否修改成功
     */
    @Override
    public boolean updateResources(Long id,ResourcesForm formData) {
        Resources entity = resourcesConverter.toEntity(formData);
        return this.updateById(entity);
    }
    
    /**
     * 删除资源
     *
     * @param ids 资源ID，多个以英文逗号(,)分割
     * @return 是否删除成功
     */
    @Override
    public boolean deleteResourcess(String ids) {
        Assert.isTrue(StrUtil.isNotBlank(ids), "删除的资源数据为空");
        // 逻辑删除
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(Long::parseLong)
                .toList();
        return this.removeByIds(idList);
    }

    @Override
    public String batchUploadFiles(String directoryPath) {
        log.info("开始批量上传文件，目录路径: {}", directoryPath);
        
        // 验证目录路径
        if (StrUtil.isBlank(directoryPath)) {
            throw new RuntimeException("目录路径不能为空");
        }
        
        Path dirPath = Paths.get(directoryPath);
        if (!Files.exists(dirPath) || !Files.isDirectory(dirPath)) {
            throw new RuntimeException("目录不存在或不是有效目录: " + directoryPath);
        }
        
        final int[] successCount = {0};
        final int[] skipCount = {0};
        final int[] errorCount = {0};
        final List<String> errorMessages = new ArrayList<>();
        
        try {
            // 遍历目录下的所有文件
            Files.walk(dirPath)
                    .filter(Files::isRegularFile)
                    .forEach(filePath -> {
                        try {
                            File file = filePath.toFile();
                            String fileName = file.getName();
                            
                            log.info("处理文件: {}", fileName);
                            
                            // 检查文件扩展名是否在允许的白名单中
                            if (!filenameMappingConfig.isAllowedFileExtension(fileName)) {
                                String extension = getFileType(fileName);
                                log.warn("文件扩展名不在允许列表中，跳过: {} (扩展名: {})", fileName, extension);
                                skipCount[0]++;
                                errorMessages.add(fileName + ": 文件扩展名不在允许列表中 (" + (extension.equals("unknown") ? "无扩展名" : extension) + ")");
                                return;
                            }
                            
                            // 检查文件名是否已存在
                            long count = this.count(new LambdaQueryWrapper<Resources>()
                                    .eq(Resources::getFileName, fileName)
                            );
                            
                            if (count > 0) {
                                log.info("文件已存在，跳过: {}", fileName);
                                skipCount[0]++;
                                return;
                            }
                            
                            // 上传文件到OSS
                            FileInfo fileInfo = uploadFileToOSS(file);
                            if (fileInfo == null) {
                                log.error("文件上传失败: {}", fileName);
                                errorCount[0]++;
                                errorMessages.add(fileName + ": 文件上传失败");
                                return;
                            }
                            
                            // 从文件名解析年级和科目ID
                            String gradeId = extractGradeFromFileName(fileName);
                            String subjectId = extractSubjectFromFileName(fileName);
                            
                            // 创建资源记录
                            ResourcesForm formData = new ResourcesForm();
                            formData.setUserId(SecurityUtils.getUserId());
                            formData.setTitle(fileName.substring(0, fileName.lastIndexOf('.') > 0 ? fileName.lastIndexOf('.') : fileName.length()));
                            formData.setDescription(null);
                            // 使用解析出的ID，如果没有解析到则使用空字符串
                            formData.setGrade(StrUtil.isNotBlank(gradeId) ? gradeId : "");
                            formData.setSubject(StrUtil.isNotBlank(subjectId) ? subjectId : "");
                            formData.setVersion("通用版");
                            formData.setType("试卷");
                            formData.setFileUrl(fileInfo.getUrl());
                            formData.setStorageType(1);
                            formData.setFileName(fileName);
                            formData.setFileSize(file.length());
                            formData.setFileType(getFileType(fileName));
                            formData.setPointsRequired(0);
                            formData.setDownloadCount(0);
                            formData.setLikeCount(0);
                            formData.setFavoriteCount(0);
                            formData.setStatus(1);
                            formData.setIsFeatured(0);
                            
                            boolean saved = saveResources(formData);
                            if (saved) {
                                log.info("资源记录创建成功: {}", fileName);
                                successCount[0]++;
                            } else {
                                log.error("资源记录创建失败: {}", fileName);
                                errorCount[0]++;
                                errorMessages.add(fileName + ": 资源记录创建失败");
                            }
                            
                        } catch (Exception e) {
                            log.error("处理文件失败: {}", filePath, e);
                            errorCount[0]++;
                            errorMessages.add(filePath.getFileName().toString() + ": " + e.getMessage());
                        }
                    });
            
            // 构建返回信息
            StringBuilder result = new StringBuilder();
            result.append(String.format("批量上传完成。成功: %d, 跳过: %d, 失败: %d", successCount[0], skipCount[0], errorCount[0]));
            if (!errorMessages.isEmpty()) {
                result.append("\n失败详情:\n");
                result.append(String.join("\n", errorMessages));
            }
            
            return result.toString();
            
        } catch (IOException e) {
            log.error("遍历目录失败: {}", directoryPath, e);
            throw new RuntimeException("遍历目录失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 上传文件到OSS
     */
    private FileInfo uploadFileToOSS(File file) {
        try {
            // 创建MultipartFile包装类
            MultipartFile multipartFile = new FileMultipartFile(file);
            return fileService.uploadFile(multipartFile);
        } catch (Exception e) {
            log.error("上传文件到OSS失败: {}", file.getName(), e);
            return null;
        }
    }
    
    /**
     * 从文件名中提取年级ID
     * 返回字典ID（1-12），而不是年级名称
     */
    private String extractGradeFromFileName(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return null;
        }
        
        // 遍历年级映射，查找文件名中是否包含对应的关键词
        Map<String, String> gradeMapping = filenameMappingConfig.getGradeMapping();
        for (Map.Entry<String, String> entry : gradeMapping.entrySet()) {
            if (fileName.contains(entry.getKey())) {
                return entry.getValue(); // 返回ID而不是名称
            }
        }
        
        return null;
    }
    
    /**
     * 从文件名中提取科目ID
     * 返回字典ID（1-N），而不是科目名称
     */
    private String extractSubjectFromFileName(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return null;
        }
        
        // 遍历科目映射，查找文件名中是否包含对应的关键词
        Map<String, String> subjectMapping = filenameMappingConfig.getSubjectMapping();
        for (Map.Entry<String, String> entry : subjectMapping.entrySet()) {
            if (fileName.contains(entry.getKey())) {
                return entry.getValue(); // 返回ID而不是名称
            }
        }
        
        return null;
    }
    
    /**
     * 获取文件类型
     */
    private String getFileType(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return "unknown";
        }
        
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1).toLowerCase();
        }
        
        return "unknown";
    }
    
    /**
     * File转MultipartFile的包装类
     */
    private static class FileMultipartFile implements MultipartFile {
        private final File file;
        private final String contentType;
        
        public FileMultipartFile(File file) {
            this.file = file;
            String contentTypeValue = null;
            try {
                contentTypeValue = Files.probeContentType(file.toPath());
            } catch (IOException e) {
                // 忽略异常，使用默认值null
            }
            this.contentType = contentTypeValue;
        }
        
        @Override
        public String getName() {
            return "file";
        }
        
        @Override
        public String getOriginalFilename() {
            return file.getName();
        }
        
        @Override
        public String getContentType() {
            return contentType;
        }
        
        @Override
        public boolean isEmpty() {
            return file.length() == 0;
        }
        
        @Override
        public long getSize() {
            return file.length();
        }
        
        @Override
        public byte[] getBytes() throws IOException {
            return Files.readAllBytes(file.toPath());
        }
        
        @Override
        public java.io.InputStream getInputStream() throws IOException {
            return new FileInputStream(file);
        }
        
        @Override
        public void transferTo(File dest) throws IOException, IllegalStateException {
            FileUtil.copy(file, dest, true);
        }
    }

    /**
     * 扣除积分并获取资源百度网盘信息
     *
     * @param resourceId 资源ID
     * @param points 扣除的积分数量
     * @return 百度网盘信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO deductPointsAndGetBaiduInfo(Long resourceId, Integer points) {
        log.info("[deductPointsAndGetBaiduInfo] 开始处理, resourceId: {}, 前端传递的points: {}", resourceId, points);
        
        // 获取当前用户ID
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            log.error("[deductPointsAndGetBaiduInfo] 用户未登录");
            throw new BusinessException("用户未登录");
        }
        log.info("[deductPointsAndGetBaiduInfo] 当前用户ID: {}", userId);

        // 查询资源信息
        Resources resource = this.getById(resourceId);
        if (resource == null) {
            log.error("[deductPointsAndGetBaiduInfo] 资源不存在, resourceId: {}", resourceId);
            throw new BusinessException("资源不存在");
        }
        log.info("[deductPointsAndGetBaiduInfo] 资源信息: title={}, pointsRequired={}, storageType={}", 
                resource.getTitle(), resource.getPointsRequired(), resource.getStorageType());

        // 检查资源是否有百度网盘信息
        if (resource.getStorageType() == null || resource.getStorageType() != 2) {
            log.error("[deductPointsAndGetBaiduInfo] 资源不是百度网盘类型, storageType: {}", resource.getStorageType());
            throw new BusinessException("该资源不是百度网盘资源");
        }

        if (StrUtil.isBlank(resource.getBaiduShareUrl())) {
            log.error("[deductPointsAndGetBaiduInfo] 资源没有百度网盘链接");
            throw new BusinessException("该资源没有百度网盘链接");
        }

        // 获取资源所需的积分（使用资源本身的积分需求，而不是前端传递的参数）
        Integer resourcePointsRequired = resource.getPointsRequired() != null ? resource.getPointsRequired() : 0;
        log.info("[deductPointsAndGetBaiduInfo] 资源所需积分: {} (前端传递: {})", resourcePointsRequired, points);
        
        // 检查用户是否已购买过此资源
        UserPurchaseHistoryVO purchaseHistory = userPurchaseHistoryService.getPurchaseHistory(
                userId, "resource", resourceId);
        
        if (purchaseHistory != null) {
            // 已购买过，直接返回历史记录中的信息，不扣积分
            log.info("[deductPointsAndGetBaiduInfo] 用户已购买过此资源，返回历史记录");
            com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO result = userPurchaseHistoryService.convertToBaiduNetdiskInfo(purchaseHistory);
            log.info("[deductPointsAndGetBaiduInfo] convertToBaiduNetdiskInfo返回结果: {}", result != null ? "非空" : "null");
            if (result == null) {
                log.error("[deductPointsAndGetBaiduInfo] ⚠️ convertToBaiduNetdiskInfo返回了null，但purchaseHistory不为null，这不应该发生！");
            } else {
                // 更新返回的积分信息（从SecurityContext获取最新值）
                Integer currentPoints = SecurityUtils.getUserPoints();
                if (currentPoints != null) {
                    result.setRemainingPoints(currentPoints);
                    log.info("[deductPointsAndGetBaiduInfo] 已更新返回VO中的积分为SecurityContext中的值: {}", currentPoints);
                }
            }
            return result;
        }

        // 如果资源是免费的，直接返回百度网盘信息，不扣除积分
        if (resourcePointsRequired == 0 || resourcePointsRequired == null) {
            log.info("[deductPointsAndGetBaiduInfo] 资源是免费的，不扣除积分");
            com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO vo = new com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO();
            vo.setResourceId(resourceId);
            vo.setTitle(resource.getTitle());
            vo.setBaiduShareUrl(resource.getBaiduShareUrl());
            vo.setBaiduExtractCode(resource.getBaiduExtractCode());
            vo.setPointsDeducted(0); // 免费资源，不扣积分
            
            // 获取当前用户积分用于显示（优先从SecurityContext获取）
            Integer remainingPoints = SecurityUtils.getUserPoints();
            if (remainingPoints == null) {
                User user = userService.getById(userId);
                remainingPoints = user != null && user.getPoints() != null ? user.getPoints() : 0;
                SecurityUtils.updateUserPoints(remainingPoints);
            }
            vo.setRemainingPoints(remainingPoints);
            log.info("[deductPointsAndGetBaiduInfo] 免费资源处理完成, 用户剩余积分: {}", remainingPoints);
            
            // 保存购买历史记录（即使是免费资源也记录，避免重复检查）
            userPurchaseHistoryService.savePurchaseHistory(
                    userId, "resource", resourceId, 0,
                    resource.getBaiduShareUrl(), resource.getBaiduExtractCode(), resource.getTitle());
            
            // 增加资源下载次数
            resource.setDownloadCount((resource.getDownloadCount() != null ? resource.getDownloadCount() : 0) + 1);
            this.updateById(resource);
            
            return vo;
        }

        // 未购买过且需要积分，需要扣除积分
        log.info("[deductPointsAndGetBaiduInfo] 资源需要积分: {}", resourcePointsRequired);
        
        // 优先从SecurityContext中的SysUserDetails获取积分（登录时已加载）
        Integer currentPoints = SecurityUtils.getUserPoints();
        log.info("[deductPointsAndGetBaiduInfo] 从SecurityContext获取的积分: {}", currentPoints);
        
        // 如果SecurityContext中没有积分信息，则从数据库查询
        if (currentPoints == null) {
            log.info("[deductPointsAndGetBaiduInfo] SecurityContext中没有积分信息，从数据库查询");
            User user = userService.getById(userId);
            if (user == null) {
                log.error("[deductPointsAndGetBaiduInfo] 用户不存在, userId: {}", userId);
                throw new BusinessException("用户不存在");
            }
            currentPoints = user.getPoints() != null ? user.getPoints() : 0;
            log.info("[deductPointsAndGetBaiduInfo] 从数据库查询的用户当前积分: {}", currentPoints);
            // 更新到SecurityContext中，供后续使用
            SecurityUtils.updateUserPoints(currentPoints);
        }
        
        if (currentPoints < resourcePointsRequired) {
            log.warn("[deductPointsAndGetBaiduInfo] 积分不足, 当前积分: {}, 需要积分: {}", currentPoints, resourcePointsRequired);
            throw new BusinessException("积分不足，当前积分：" + currentPoints + "，需要积分：" + resourcePointsRequired);
        }

        // 扣除积分（使用资源本身的积分需求）
        log.info("[deductPointsAndGetBaiduInfo] 开始扣除积分: {}", resourcePointsRequired);
        int updatedRows = this.baseMapper.deductUserPoints(userId, resourcePointsRequired);
        if (updatedRows == 0) {
            log.error("[deductPointsAndGetBaiduInfo] 扣除积分失败, userId: {}, points: {}", userId, resourcePointsRequired);
            throw new BusinessException("扣除积分失败");
        }
        log.info("[deductPointsAndGetBaiduInfo] 积分扣除成功, 更新行数: {}", updatedRows);

        // 查询扣除后的积分余额
        User updatedUser = userService.getById(userId);
        Integer remainingPoints = updatedUser.getPoints() != null ? updatedUser.getPoints() : 0;
        log.info("[deductPointsAndGetBaiduInfo] 扣除后剩余积分: {}", remainingPoints);
        
        // 更新SecurityContext中的积分值，避免下次请求再次查询数据库
        SecurityUtils.updateUserPoints(remainingPoints);
        log.info("[deductPointsAndGetBaiduInfo] 已更新SecurityContext中的积分: {}", remainingPoints);

        // 插入积分交易记录
        String description = String.format("获取资源《%s》的百度网盘信息，扣除 %d 积分", resource.getTitle(), resourcePointsRequired);
        this.baseMapper.insertPointTransaction(userId, -resourcePointsRequired, resourceId, description);
        log.info("[deductPointsAndGetBaiduInfo] 积分交易记录已保存");

        // 保存购买历史记录
        userPurchaseHistoryService.savePurchaseHistory(
                userId, "resource", resourceId, resourcePointsRequired,
                resource.getBaiduShareUrl(), resource.getBaiduExtractCode(), resource.getTitle());
        log.info("[deductPointsAndGetBaiduInfo] 购买历史记录已保存");

        // 增加资源下载次数
        resource.setDownloadCount((resource.getDownloadCount() != null ? resource.getDownloadCount() : 0) + 1);
        this.updateById(resource);

        // 构建返回结果
        com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO vo = new com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO();
        vo.setResourceId(resourceId);
        vo.setTitle(resource.getTitle());
        vo.setBaiduShareUrl(resource.getBaiduShareUrl());
        vo.setBaiduExtractCode(resource.getBaiduExtractCode());
        vo.setPointsDeducted(resourcePointsRequired);
        vo.setRemainingPoints(remainingPoints);

        log.info("[deductPointsAndGetBaiduInfo] 处理完成, 扣除积分: {}, 剩余积分: {}", resourcePointsRequired, remainingPoints);
        return vo;
    }

    /**
     * 扣除积分并获取资源下载信息（直接下载资源）
     *
     * @param resourceId 资源ID
     * @param points 扣除的积分数量
     * @return 资源下载信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public com.youlai.boot.study.model.vo.ResourceDownloadInfoVO deductPointsAndGetDownloadInfo(Long resourceId, Integer points) {
        log.info("[deductPointsAndGetDownloadInfo] 开始处理, resourceId: {}, 前端传递的points: {}", resourceId, points);
        
        // 获取当前用户ID
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            log.error("[deductPointsAndGetDownloadInfo] 用户未登录");
            throw new BusinessException("用户未登录");
        }
        log.info("[deductPointsAndGetDownloadInfo] 当前用户ID: {}", userId);

        // 查询资源信息
        Resources resource = this.getById(resourceId);
        if (resource == null) {
            log.error("[deductPointsAndGetDownloadInfo] 资源不存在, resourceId: {}", resourceId);
            throw new BusinessException("资源不存在");
        }
        log.info("[deductPointsAndGetDownloadInfo] 资源信息: title={}, pointsRequired={}, storageType={}", 
                resource.getTitle(), resource.getPointsRequired(), resource.getStorageType());

        // 检查资源是否为直接下载类型
        if (resource.getStorageType() == null || resource.getStorageType() != 1) {
            log.error("[deductPointsAndGetDownloadInfo] 资源不是直接下载类型, storageType: {}", resource.getStorageType());
            throw new BusinessException("该资源不是直接下载资源");
        }

        if (StrUtil.isBlank(resource.getFileUrl())) {
            log.error("[deductPointsAndGetDownloadInfo] 资源没有文件下载链接");
            throw new BusinessException("该资源没有文件下载链接");
        }

        // 获取资源所需的积分（使用资源本身的积分需求，而不是前端传递的参数）
        Integer resourcePointsRequired = resource.getPointsRequired() != null ? resource.getPointsRequired() : 0;
        log.info("[deductPointsAndGetDownloadInfo] 资源所需积分: {} (前端传递: {})", resourcePointsRequired, points);
        
        // 检查用户是否已购买过此资源
        UserPurchaseHistoryVO purchaseHistory = userPurchaseHistoryService.getPurchaseHistory(
                userId, "resource", resourceId);
        
        if (purchaseHistory != null) {
            // 已购买过，直接返回历史记录中的信息，不扣积分
            log.info("[deductPointsAndGetDownloadInfo] 用户已购买过此资源，返回历史记录中的信息");
            com.youlai.boot.study.model.vo.ResourceDownloadInfoVO vo = new com.youlai.boot.study.model.vo.ResourceDownloadInfoVO();
            vo.setResourceId(resourceId);
            vo.setTitle(resource.getTitle());
            
            // 如果是OSS文件，生成带签名的URL（有效期60分钟）
            String fileUrl = resource.getFileUrl();
            if (StrUtil.isNotBlank(fileUrl) && (fileUrl.contains("oss-cn-") || fileUrl.contains("aliyuncs.com"))) {
                log.info("[deductPointsAndGetDownloadInfo] 检测到OSS文件，生成签名URL: {}", fileUrl);
                String signedUrl = fileService.generateSignedUrl(fileUrl, 60);
                vo.setFileUrl(signedUrl);
                log.info("[deductPointsAndGetDownloadInfo] 签名URL生成完成: {}", signedUrl);
            } else {
                vo.setFileUrl(fileUrl);
            }
            
            vo.setPointsDeducted(0); // 已购买过，不扣积分
            // 获取当前用户积分用于显示（优先从SecurityContext获取）
            Integer remainingPoints = SecurityUtils.getUserPoints();
            if (remainingPoints == null) {
                User user = userService.getById(userId);
                remainingPoints = user != null && user.getPoints() != null ? user.getPoints() : 0;
                SecurityUtils.updateUserPoints(remainingPoints);
            }
            vo.setRemainingPoints(remainingPoints);
            log.info("[deductPointsAndGetDownloadInfo] 已购买路径返回, resourceId: {}, remainingPoints: {}", resourceId, remainingPoints);
            return vo;
        }

        // 如果资源是免费的，直接返回下载链接，不扣除积分
        if (resourcePointsRequired == 0 || resourcePointsRequired == null) {
            log.info("[deductPointsAndGetDownloadInfo] 资源是免费的，不扣除积分");
            com.youlai.boot.study.model.vo.ResourceDownloadInfoVO vo = new com.youlai.boot.study.model.vo.ResourceDownloadInfoVO();
            vo.setResourceId(resourceId);
            vo.setTitle(resource.getTitle());
            
            // 如果是OSS文件，生成带签名的URL（有效期60分钟）
            String fileUrl = resource.getFileUrl();
            if (StrUtil.isNotBlank(fileUrl) && (fileUrl.contains("oss-cn-") || fileUrl.contains("aliyuncs.com"))) {
                log.info("[deductPointsAndGetDownloadInfo] 检测到OSS文件，生成签名URL: {}", fileUrl);
                String signedUrl = fileService.generateSignedUrl(fileUrl, 60);
                vo.setFileUrl(signedUrl);
                log.info("[deductPointsAndGetDownloadInfo] 签名URL生成完成: {}", signedUrl);
            } else {
                vo.setFileUrl(fileUrl);
            }
            
            vo.setPointsDeducted(0); // 免费资源，不扣积分
            
            // 获取当前用户积分用于显示（优先从SecurityContext获取）
            Integer remainingPoints = SecurityUtils.getUserPoints();
            if (remainingPoints == null) {
                User user = userService.getById(userId);
                remainingPoints = user != null && user.getPoints() != null ? user.getPoints() : 0;
                SecurityUtils.updateUserPoints(remainingPoints);
            }
            vo.setRemainingPoints(remainingPoints);
            log.info("[deductPointsAndGetDownloadInfo] 免费资源处理完成, 用户剩余积分: {}", remainingPoints);
            
            // 保存购买历史记录（即使是免费资源也记录，避免重复检查）
            userPurchaseHistoryService.savePurchaseHistory(
                    userId, "resource", resourceId, 0,
                    resource.getFileUrl(), null, resource.getTitle());
            
            // 增加资源下载次数
            resource.setDownloadCount((resource.getDownloadCount() != null ? resource.getDownloadCount() : 0) + 1);
            this.updateById(resource);
            
            return vo;
        }

        // 未购买过且需要积分，需要扣除积分
        log.info("[deductPointsAndGetDownloadInfo] 资源需要积分: {}", resourcePointsRequired);
        
        // 优先从SecurityContext中的SysUserDetails获取积分（登录时已加载）
        Integer currentPoints = SecurityUtils.getUserPoints();
        log.info("[deductPointsAndGetDownloadInfo] 从SecurityContext获取的积分: {}", currentPoints);
        
        // 如果SecurityContext中没有积分信息，则从数据库查询
        if (currentPoints == null) {
            log.info("[deductPointsAndGetDownloadInfo] SecurityContext中没有积分信息，从数据库查询");
            User user = userService.getById(userId);
            if (user == null) {
                log.error("[deductPointsAndGetDownloadInfo] 用户不存在, userId: {}", userId);
                throw new BusinessException("用户不存在");
            }
            currentPoints = user.getPoints() != null ? user.getPoints() : 0;
            log.info("[deductPointsAndGetDownloadInfo] 从数据库查询的用户当前积分: {}", currentPoints);
            // 更新到SecurityContext中，供后续使用
            SecurityUtils.updateUserPoints(currentPoints);
        }
        
        if (currentPoints < resourcePointsRequired) {
            log.warn("[deductPointsAndGetDownloadInfo] 积分不足, 当前积分: {}, 需要积分: {}", currentPoints, resourcePointsRequired);
            throw new BusinessException("积分不足，当前积分：" + currentPoints + "，需要积分：" + resourcePointsRequired);
        }

        // 扣除积分（使用资源本身的积分需求）
        log.info("[deductPointsAndGetDownloadInfo] 开始扣除积分: {}", resourcePointsRequired);
        int updatedRows = this.baseMapper.deductUserPoints(userId, resourcePointsRequired);
        if (updatedRows == 0) {
            log.error("[deductPointsAndGetDownloadInfo] 扣除积分失败, userId: {}, points: {}", userId, resourcePointsRequired);
            throw new BusinessException("扣除积分失败");
        }
        log.info("[deductPointsAndGetDownloadInfo] 积分扣除成功, 更新行数: {}", updatedRows);

        // 查询扣除后的积分余额
        User updatedUser = userService.getById(userId);
        Integer remainingPoints = updatedUser.getPoints() != null ? updatedUser.getPoints() : 0;
        log.info("[deductPointsAndGetDownloadInfo] 扣除后剩余积分: {}", remainingPoints);
        
        // 更新SecurityContext中的积分值，避免下次请求再次查询数据库
        SecurityUtils.updateUserPoints(remainingPoints);
        log.info("[deductPointsAndGetDownloadInfo] 已更新SecurityContext中的积分: {}", remainingPoints);

        // 插入积分交易记录
        String description = String.format("下载资源《%s》，扣除 %d 积分", resource.getTitle(), resourcePointsRequired);
        this.baseMapper.insertPointTransaction(userId, -resourcePointsRequired, resourceId, description);
        log.info("[deductPointsAndGetDownloadInfo] 积分交易记录已保存");

        // 保存购买历史记录（对于直接下载资源，也保存购买历史）
        userPurchaseHistoryService.savePurchaseHistory(
                userId, "resource", resourceId, resourcePointsRequired,
                resource.getFileUrl(), null, resource.getTitle()); // fileUrl作为baiduShareUrl存储，extractCode为null
        log.info("[deductPointsAndGetDownloadInfo] 购买历史记录已保存");

        // 增加资源下载次数
        resource.setDownloadCount((resource.getDownloadCount() != null ? resource.getDownloadCount() : 0) + 1);
        this.updateById(resource);

        // 构建返回结果
        com.youlai.boot.study.model.vo.ResourceDownloadInfoVO vo = new com.youlai.boot.study.model.vo.ResourceDownloadInfoVO();
        vo.setResourceId(resourceId);
        vo.setTitle(resource.getTitle());
        
        // 如果是OSS文件，生成带签名的URL（有效期60分钟）
        String fileUrl = resource.getFileUrl();
        if (StrUtil.isNotBlank(fileUrl) && (fileUrl.contains("oss-cn-") || fileUrl.contains("aliyuncs.com"))) {
            log.info("[deductPointsAndGetDownloadInfo] 检测到OSS文件，生成签名URL: {}", fileUrl);
            String signedUrl = fileService.generateSignedUrl(fileUrl, 60);
            vo.setFileUrl(signedUrl);
            log.info("[deductPointsAndGetDownloadInfo] 签名URL生成完成: {}", signedUrl);
        } else {
            vo.setFileUrl(fileUrl);
        }
        
        vo.setPointsDeducted(resourcePointsRequired);
        vo.setRemainingPoints(remainingPoints);

        log.info("[deductPointsAndGetDownloadInfo] 扣除积分路径处理完成, resourceId: {}, 扣除积分: {}, 剩余积分: {}", 
                resourceId, resourcePointsRequired, remainingPoints);
        log.info("[deductPointsAndGetDownloadInfo] 返回VO详情: title={}, fileUrl={}, pointsDeducted={}, remainingPoints={}", 
                vo.getTitle(), vo.getFileUrl(), vo.getPointsDeducted(), vo.getRemainingPoints());
        return vo;
    }

}
