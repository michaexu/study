package com.youlai.boot.study.converter;

import org.mapstruct.Mapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.study.model.entity.Wishes;
import com.youlai.boot.study.model.form.WishesForm;

/**
 * 愿望对象转换器
 *
 * @author youlaitech
 * @since 2025-12-27 15:49
 */
@Mapper(componentModel = "spring")
public interface WishesConverter{

    WishesForm toForm(Wishes entity);

    Wishes toEntity(WishesForm formData);
}