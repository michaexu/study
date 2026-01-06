package com.youlai.boot.study.service;

import com.youlai.boot.study.model.entity.Resources;
import com.youlai.boot.study.model.form.ResourcesForm;
import com.youlai.boot.study.model.query.ResourcesQuery;
import com.youlai.boot.study.model.vo.ResourcesVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 资源服务类
 *
 * @author youlaitech
 * @since 2025-12-27 14:09
 */
public interface ResourcesService extends IService<Resources> {

    /**
     *资源分页列表
     *
     * @return {@link IPage<ResourcesVO>} 资源分页列表
     */
    IPage<ResourcesVO> getResourcesPage(ResourcesQuery queryParams);

    /**
     * 获取资源表单数据
     *
     * @param id 资源ID
     * @return 资源表单数据
     */
     ResourcesForm getResourcesFormData(Long id);

    /**
     * 新增资源
     *
     * @param formData 资源表单对象
     * @return 是否新增成功
     */
    boolean saveResources(ResourcesForm formData);

    /**
     * 修改资源
     *
     * @param id   资源ID
     * @param formData 资源表单对象
     * @return 是否修改成功
     */
    boolean updateResources(Long id, ResourcesForm formData);

    /**
     * 删除资源
     *
     * @param ids 资源ID，多个以英文逗号(,)分割
     * @return 是否删除成功
     */
    boolean deleteResourcess(String ids);

    /**
     * 批量上传文件
     * 遍历指定目录下的所有文件，判断文件名是否存在，如果不存在则上传到OSS并创建资源记录
     *
     * @param directoryPath 目录路径
     * @return 处理结果信息
     */
    String batchUploadFiles(String directoryPath);

    /**
     * 扣除积分并获取资源百度网盘信息
     *
     * @param resourceId 资源ID
     * @param points 扣除的积分数量
     * @return 百度网盘信息
     */
    com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO deductPointsAndGetBaiduInfo(Long resourceId, Integer points);

    /**
     * 扣除积分并获取资源下载信息（直接下载资源）
     *
     * @param resourceId 资源ID
     * @param points 扣除的积分数量
     * @return 资源下载信息
     */
    com.youlai.boot.study.model.vo.ResourceDownloadInfoVO deductPointsAndGetDownloadInfo(Long resourceId, Integer points);

}
