package com.youlai.boot.study.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.core.exception.BusinessException;
import com.youlai.boot.study.mapper.WishLikesMapper;
import com.youlai.boot.study.service.WishLikesService;
import com.youlai.boot.study.model.entity.WishLikes;
import com.youlai.boot.study.model.form.WishLikesForm;
import com.youlai.boot.study.model.query.WishLikesQuery;
import com.youlai.boot.study.model.vo.WishLikesVO;
import com.youlai.boot.study.converter.WishLikesConverter;

import java.util.Arrays;
import java.util.List;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;

/**
 * 愿望点赞服务实现类
 *
 * @author youlaitech
 * @since 2025-12-27 15:50
 */
@Service
@RequiredArgsConstructor
public class WishLikesServiceImpl extends ServiceImpl<WishLikesMapper, WishLikes> implements WishLikesService {

    private final WishLikesConverter wishLikesConverter;

    /**
    * 获取愿望点赞分页列表
    *
    * @param queryParams 查询参数
    * @return {@link IPage<WishLikesVO>} 愿望点赞分页列表
    */
    @Override
    public IPage<WishLikesVO> getWishLikesPage(WishLikesQuery queryParams) {
        Page<WishLikesVO> pageVO = this.baseMapper.getWishLikesPage(
                new Page<>(queryParams.getPageNum(), queryParams.getPageSize()),
                queryParams
        );
        return pageVO;
    }
    
    /**
     * 获取愿望点赞表单数据
     *
     * @param id 愿望点赞ID
     * @return 愿望点赞表单数据
     */
    @Override
    public WishLikesForm getWishLikesFormData(Long id) {
        WishLikes entity = this.getById(id);
        return wishLikesConverter.toForm(entity);
    }
    
    /**
     * 新增愿望点赞
     *
     * @param formData 愿望点赞表单对象
     * @return 是否新增成功
     */
    @Override
    public boolean saveWishLikes(WishLikesForm formData) {
        // 检查是否已经点赞
        long count = this.count(new LambdaQueryWrapper<WishLikes>()
                .eq(WishLikes::getWishId, formData.getWishId())
                .eq(WishLikes::getUserId, formData.getUserId())
        );
        
        if (count > 0) {
            throw new BusinessException("您已经点过赞了，不能重复点赞");
        }
        
        WishLikes entity = wishLikesConverter.toEntity(formData);
        return this.save(entity);
    }
    
    /**
     * 更新愿望点赞
     *
     * @param id   愿望点赞ID
     * @param formData 愿望点赞表单对象
     * @return 是否修改成功
     */
    @Override
    public boolean updateWishLikes(Long id,WishLikesForm formData) {
        WishLikes entity = wishLikesConverter.toEntity(formData);
        return this.updateById(entity);
    }
    
    /**
     * 删除愿望点赞
     *
     * @param ids 愿望点赞ID，多个以英文逗号(,)分割
     * @return 是否删除成功
     */
    @Override
    public boolean deleteWishLikess(String ids) {
        Assert.isTrue(StrUtil.isNotBlank(ids), "删除的愿望点赞数据为空");
        // 逻辑删除
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(Long::parseLong)
                .toList();
        return this.removeByIds(idList);
    }

}
