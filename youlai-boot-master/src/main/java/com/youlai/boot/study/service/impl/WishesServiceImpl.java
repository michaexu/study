package com.youlai.boot.study.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.study.mapper.WishesMapper;
import com.youlai.boot.study.service.WishesService;
import com.youlai.boot.study.model.entity.Wishes;
import com.youlai.boot.study.model.form.WishesForm;
import com.youlai.boot.study.model.query.WishesQuery;
import com.youlai.boot.study.model.vo.WishesVO;
import com.youlai.boot.study.converter.WishesConverter;

import java.util.Arrays;
import java.util.List;
import java.time.LocalDateTime;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;

/**
 * 愿望服务实现类
 *
 * @author youlaitech
 * @since 2025-12-27 15:49
 */
@Service
@RequiredArgsConstructor
public class WishesServiceImpl extends ServiceImpl<WishesMapper, Wishes> implements WishesService {

    private final WishesConverter wishesConverter;

    /**
    * 获取愿望分页列表
    *
    * @param queryParams 查询参数
    * @return {@link IPage<WishesVO>} 愿望分页列表
    */
    @Override
    public IPage<WishesVO> getWishesPage(WishesQuery queryParams) {
        Page<WishesVO> pageVO = this.baseMapper.getWishesPage(
                new Page<>(queryParams.getPageNum(), queryParams.getPageSize()),
                queryParams
        );
        return pageVO;
    }
    
    /**
     * 获取愿望表单数据
     *
     * @param id 愿望ID
     * @return 愿望表单数据
     */
    @Override
    public WishesForm getWishesFormData(Long id) {
        Wishes entity = this.getById(id);
        return wishesConverter.toForm(entity);
    }
    
    /**
     * 新增愿望
     *
     * @param formData 愿望表单对象
     * @return 是否新增成功
     */
    @Override
    public boolean saveWishes(WishesForm formData) {
        Wishes entity = wishesConverter.toEntity(formData);
        // 自动设置创建时间和更新时间
        LocalDateTime now = LocalDateTime.now();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        // 设置默认值
        if (entity.getLikes() == null) {
            entity.setLikes(0);
        }
        if (entity.getTargetLikes() == null) {
            entity.setTargetLikes(50);
        }
        if (entity.getCommentCount() == null) {
            entity.setCommentCount(0);
        }
        if (entity.getStatus() == null || entity.getStatus().isEmpty()) {
            entity.setStatus("active");
        }
        return this.save(entity);
    }
    
    /**
     * 更新愿望
     *
     * @param id   愿望ID
     * @param formData 愿望表单对象
     * @return 是否修改成功
     */
    @Override
    public boolean updateWishes(Long id,WishesForm formData) {
        // 先查询原有实体，保留创建时间
        Wishes existingEntity = this.getById(id);
        if (existingEntity == null) {
            return false;
        }
        
        Wishes entity = wishesConverter.toEntity(formData);
        entity.setId(id);
        // 保留原有的创建时间
        entity.setCreateTime(existingEntity.getCreateTime());
        // 自动设置更新时间
        entity.setUpdateTime(LocalDateTime.now());
        return this.updateById(entity);
    }
    
    /**
     * 删除愿望
     *
     * @param ids 愿望ID，多个以英文逗号(,)分割
     * @return 是否删除成功
     */
    @Override
    public boolean deleteWishess(String ids) {
        Assert.isTrue(StrUtil.isNotBlank(ids), "删除的愿望数据为空");
        // 逻辑删除
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(Long::parseLong)
                .toList();
        return this.removeByIds(idList);
    }

}
