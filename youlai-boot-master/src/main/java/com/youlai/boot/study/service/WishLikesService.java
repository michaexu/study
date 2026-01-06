package com.youlai.boot.study.service;

import com.youlai.boot.study.model.entity.WishLikes;
import com.youlai.boot.study.model.form.WishLikesForm;
import com.youlai.boot.study.model.query.WishLikesQuery;
import com.youlai.boot.study.model.vo.WishLikesVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 愿望点赞服务类
 *
 * @author youlaitech
 * @since 2025-12-27 15:50
 */
public interface WishLikesService extends IService<WishLikes> {

    /**
     *愿望点赞分页列表
     *
     * @return {@link IPage<WishLikesVO>} 愿望点赞分页列表
     */
    IPage<WishLikesVO> getWishLikesPage(WishLikesQuery queryParams);

    /**
     * 获取愿望点赞表单数据
     *
     * @param id 愿望点赞ID
     * @return 愿望点赞表单数据
     */
     WishLikesForm getWishLikesFormData(Long id);

    /**
     * 新增愿望点赞
     *
     * @param formData 愿望点赞表单对象
     * @return 是否新增成功
     */
    boolean saveWishLikes(WishLikesForm formData);

    /**
     * 修改愿望点赞
     *
     * @param id   愿望点赞ID
     * @param formData 愿望点赞表单对象
     * @return 是否修改成功
     */
    boolean updateWishLikes(Long id, WishLikesForm formData);

    /**
     * 删除愿望点赞
     *
     * @param ids 愿望点赞ID，多个以英文逗号(,)分割
     * @return 是否删除成功
     */
    boolean deleteWishLikess(String ids);

}
