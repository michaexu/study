package com.youlai.boot.study.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youlai.boot.study.model.entity.WishLikes;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.study.model.query.WishLikesQuery;
import com.youlai.boot.study.model.vo.WishLikesVO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 愿望点赞Mapper接口
 *
 * @author youlaitech
 * @since 2025-12-27 15:50
 */
@Mapper
public interface WishLikesMapper extends BaseMapper<WishLikes> {

    /**
     * 获取愿望点赞分页数据
     *
     * @param page 分页对象
     * @param queryParams 查询参数
     * @return {@link Page<WishLikesVO>} 愿望点赞分页列表
     */
    Page<WishLikesVO> getWishLikesPage(Page<WishLikesVO> page, WishLikesQuery queryParams);

}
