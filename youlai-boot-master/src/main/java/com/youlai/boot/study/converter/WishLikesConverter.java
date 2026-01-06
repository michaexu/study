package com.youlai.boot.study.converter;

import org.mapstruct.Mapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.study.model.entity.WishLikes;
import com.youlai.boot.study.model.form.WishLikesForm;

/**
 * 愿望点赞对象转换器
 *
 * @author youlaitech
 * @since 2025-12-27 15:50
 */
@Mapper(componentModel = "spring")
public interface WishLikesConverter{

    WishLikesForm toForm(WishLikes entity);

    WishLikes toEntity(WishLikesForm formData);
}