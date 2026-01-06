package com.youlai.boot.study.model.query;

import com.youlai.boot.common.base.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 资源分页查询对象
 *
 * @author youlaitech
 * @since 2025-12-27 14:09
 */
@Schema(description ="资源查询对象")
@Getter
@Setter
public class ResourcesQuery extends BasePageQuery {

}
