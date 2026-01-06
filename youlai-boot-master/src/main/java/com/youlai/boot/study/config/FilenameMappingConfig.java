package com.youlai.boot.study.config;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 文件名映射配置
 * 用于维护文件名中的年级和科目关键词到字典ID的映射关系
 * 
 * 可以通过 application.yml 配置文件扩展映射关系，格式如下：
 * study:
 *   filename:
 *     mapping:
 *       grade-mapping:
 *         一年级: "1"
 *         二年级: "2"
 *         ...
 *       subject-mapping:
 *         语文: "1"
 *         数学: "2"
 *         ...
 *
 * @author youlaitech
 * @since 2025-12-29
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "study.filename.mapping")
public class FilenameMappingConfig {

    /**
     * 年级关键词到ID的映射
     * key: 文件名中可能出现的年级关键词（如：一年级、七年级、高一）
     * value: 对应的字典ID（1-12）
     */
    private Map<String, String> gradeMapping = new HashMap<>();

    /**
     * 科目关键词到ID的映射
     * key: 文件名中可能出现的科目关键词（如：语文、数学、英语）
     * value: 对应的字典ID（1-N）
     */
    private Map<String, String> subjectMapping = new HashMap<>();

    /**
     * 初始化默认映射关系
     * 如果配置文件中没有配置，则使用默认值
     * 如果配置文件中有部分配置，则补充默认值（配置文件中的值优先）
     */
    @PostConstruct
    public void initDefaultMappings() {
        // 定义默认年级映射（1-12）
        Map<String, String> defaultGradeMapping = new HashMap<>();
        defaultGradeMapping.put("一年级", "1");
        defaultGradeMapping.put("二年级", "2");
        defaultGradeMapping.put("三年级", "3");
        defaultGradeMapping.put("四年级", "4");
        defaultGradeMapping.put("五年级", "5");
        defaultGradeMapping.put("六年级", "6");
        defaultGradeMapping.put("七年级", "7");
        defaultGradeMapping.put("八年级", "8");
        defaultGradeMapping.put("九年级", "9");
        defaultGradeMapping.put("高一", "10");
        defaultGradeMapping.put("高二", "11");
        defaultGradeMapping.put("高三", "12");
        
        // 定义默认科目映射
        Map<String, String> defaultSubjectMapping = new HashMap<>();
        defaultSubjectMapping.put("语文", "1");
        defaultSubjectMapping.put("数学", "2");
        defaultSubjectMapping.put("英语", "3");
        defaultSubjectMapping.put("科学", "4");
        defaultSubjectMapping.put("美术", "5");
        defaultSubjectMapping.put("音乐", "6");
        defaultSubjectMapping.put("体育", "7");
        defaultSubjectMapping.put("手抄报", "8");
        defaultSubjectMapping.put("物理", "9");
        defaultSubjectMapping.put("化学", "10");
        defaultSubjectMapping.put("生物", "11");
        defaultSubjectMapping.put("历史", "12");
        defaultSubjectMapping.put("地理", "13");
        defaultSubjectMapping.put("政治", "14");
        defaultSubjectMapping.put("思想品德", "15");
        
        // 如果配置文件中已经有映射，则合并默认值（配置文件中的值优先）
        // 如果配置文件中没有映射，则使用默认值
        if (gradeMapping == null || gradeMapping.isEmpty()) {
            gradeMapping = new HashMap<>(defaultGradeMapping);
        } else {
            // 合并默认值（配置文件中的值优先）
            defaultGradeMapping.forEach((k, v) -> gradeMapping.putIfAbsent(k, v));
        }

        if (subjectMapping == null || subjectMapping.isEmpty()) {
            subjectMapping = new HashMap<>(defaultSubjectMapping);
        } else {
            // 合并默认值（配置文件中的值优先）
            defaultSubjectMapping.forEach((k, v) -> subjectMapping.putIfAbsent(k, v));
        }
        
        // 初始化允许的文件扩展名白名单
        initAllowedFileExtensions();
    }

    /**
     * 根据年级关键词获取对应的ID
     *
     * @param keyword 年级关键词
     * @return 对应的ID，如果不存在则返回null
     */
    public String getGradeId(String keyword) {
        return gradeMapping.get(keyword);
    }

    /**
     * 根据科目关键词获取对应的ID
     *
     * @param keyword 科目关键词
     * @return 对应的ID，如果不存在则返回null
     */
    public String getSubjectId(String keyword) {
        return subjectMapping.get(keyword);
    }
    
    /**
     * 允许的文件扩展名白名单
     * 用于过滤批量上传时的文件类型
     * 可以通过配置文件扩展，格式：study.filename.mapping.allowed-file-extensions: pdf,doc,docx,...
     */
    private Set<String> allowedFileExtensions = new HashSet<>();
    
    /**
     * 初始化允许的文件扩展名白名单
     */
    private void initAllowedFileExtensions() {
        if (allowedFileExtensions == null || allowedFileExtensions.isEmpty()) {
            allowedFileExtensions = new HashSet<>();
            // 文档类型
            allowedFileExtensions.add("pdf");
            allowedFileExtensions.add("doc");
            allowedFileExtensions.add("docx");
            allowedFileExtensions.add("txt");
            allowedFileExtensions.add("rtf");
            // 演示文稿类型
            allowedFileExtensions.add("ppt");
            allowedFileExtensions.add("pptx");
            // 表格类型
            allowedFileExtensions.add("xls");
            allowedFileExtensions.add("xlsx");
            allowedFileExtensions.add("csv");
            // 图片类型
            allowedFileExtensions.add("jpg");
            allowedFileExtensions.add("jpeg");
            allowedFileExtensions.add("png");
            allowedFileExtensions.add("gif");
            allowedFileExtensions.add("bmp");
            allowedFileExtensions.add("webp");
            // 压缩文件类型
            allowedFileExtensions.add("zip");
            allowedFileExtensions.add("rar");
            allowedFileExtensions.add("7z");
        }
    }
    
    /**
     * 检查文件扩展名是否在允许的白名单中
     *
     * @param fileName 文件名
     * @return 如果文件扩展名在白名单中返回true，否则返回false
     */
    public boolean isAllowedFileExtension(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return false;
        }
        
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            String extension = fileName.substring(lastDotIndex + 1).toLowerCase();
            return allowedFileExtensions.contains(extension);
        }
        
        return false;
    }
    
    /**
     * 获取允许的文件扩展名列表（用于日志或展示）
     *
     * @return 允许的文件扩展名集合
     */
    public Set<String> getAllowedFileExtensions() {
        return new HashSet<>(allowedFileExtensions);
    }
}

