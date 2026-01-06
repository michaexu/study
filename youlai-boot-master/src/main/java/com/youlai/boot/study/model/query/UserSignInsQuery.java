package com.youlai.boot.study.model.query;

import com.youlai.boot.common.base.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户签到记录分页查询对象
 *
 * @author youlaitech
 * @since 2025-12-27 19:55
 */
@Schema(description ="用户签到记录查询对象")
@Getter
@Setter
public class UserSignInsQuery extends BasePageQuery {

}
