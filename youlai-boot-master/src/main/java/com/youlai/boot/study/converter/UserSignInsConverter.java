package com.youlai.boot.study.converter;

import org.mapstruct.Mapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.study.model.entity.UserSignIns;
import com.youlai.boot.study.model.form.UserSignInsForm;

/**
 * 用户签到记录对象转换器
 *
 * @author youlaitech
 * @since 2025-12-27 19:55
 */
@Mapper(componentModel = "spring")
public interface UserSignInsConverter{

    UserSignInsForm toForm(UserSignIns entity);

    UserSignIns toEntity(UserSignInsForm formData);
}