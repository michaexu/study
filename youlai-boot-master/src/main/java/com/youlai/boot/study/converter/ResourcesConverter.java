package com.youlai.boot.study.converter;

import org.mapstruct.Mapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.study.model.entity.Resources;
import com.youlai.boot.study.model.form.ResourcesForm;

/**
 * 资源对象转换器
 *
 * @author youlaitech
 * @since 2025-12-27 14:09
 */
@Mapper(componentModel = "spring")
public interface ResourcesConverter{

    ResourcesForm toForm(Resources entity);

    Resources toEntity(ResourcesForm formData);
}