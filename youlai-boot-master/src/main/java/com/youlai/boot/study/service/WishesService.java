package com.youlai.boot.study.service;

import com.youlai.boot.study.model.entity.Wishes;
import com.youlai.boot.study.model.form.WishesForm;
import com.youlai.boot.study.model.query.WishesQuery;
import com.youlai.boot.study.model.vo.WishesVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 愿望服务类
 *
 * @author youlaitech
 * @since 2025-12-27 15:49
 */
public interface WishesService extends IService<Wishes> {

    /**
     *愿望分页列表
     *
     * @return {@link IPage<WishesVO>} 愿望分页列表
     */
    IPage<WishesVO> getWishesPage(WishesQuery queryParams);

    /**
     * 获取愿望表单数据
     *
     * @param id 愿望ID
     * @return 愿望表单数据
     */
     WishesForm getWishesFormData(Long id);

    /**
     * 新增愿望
     *
     * @param formData 愿望表单对象
     * @return 是否新增成功
     */
    boolean saveWishes(WishesForm formData);

    /**
     * 修改愿望
     *
     * @param id   愿望ID
     * @param formData 愿望表单对象
     * @return 是否修改成功
     */
    boolean updateWishes(Long id, WishesForm formData);

    /**
     * 删除愿望
     *
     * @param ids 愿望ID，多个以英文逗号(,)分割
     * @return 是否删除成功
     */
    boolean deleteWishess(String ids);

}
