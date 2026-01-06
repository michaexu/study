package com.youlai.boot.study.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youlai.boot.study.model.entity.Wishes;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.study.model.query.WishesQuery;
import com.youlai.boot.study.model.vo.WishesVO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 愿望Mapper接口
 *
 * @author youlaitech
 * @since 2025-12-27 15:49
 */
@Mapper
public interface WishesMapper extends BaseMapper<Wishes> {

    /**
     * 获取愿望分页数据
     *
     * @param page 分页对象
     * @param queryParams 查询参数
     * @return {@link Page<WishesVO>} 愿望分页列表
     */
    Page<WishesVO> getWishesPage(Page<WishesVO> page, WishesQuery queryParams);

}
