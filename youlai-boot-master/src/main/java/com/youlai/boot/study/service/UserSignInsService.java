package com.youlai.boot.study.service;

import com.youlai.boot.study.model.entity.UserSignIns;
import com.youlai.boot.study.model.form.UserSignInsForm;
import com.youlai.boot.study.model.query.UserSignInsQuery;
import com.youlai.boot.study.model.vo.UserSignInsVO;
import com.youlai.boot.study.model.vo.UserSignInStatusVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 用户签到记录服务类
 *
 * @author youlaitech
 * @since 2025-12-27 19:55
 */
public interface UserSignInsService extends IService<UserSignIns> {

    /**
     *用户签到记录分页列表
     *
     * @return {@link IPage<UserSignInsVO>} 用户签到记录分页列表
     */
    IPage<UserSignInsVO> getUserSignInsPage(UserSignInsQuery queryParams);

    /**
     * 获取用户签到记录表单数据
     *
     * @param id 用户签到记录ID
     * @return 用户签到记录表单数据
     */
     UserSignInsForm getUserSignInsFormData(Long id);

    /**
     * 新增用户签到记录
     *
     * @param formData 用户签到记录表单对象
     * @return 是否新增成功
     */
    boolean saveUserSignIns(UserSignInsForm formData);

    /**
     * 修改用户签到记录
     *
     * @param id   用户签到记录ID
     * @param formData 用户签到记录表单对象
     * @return 是否修改成功
     */
    boolean updateUserSignIns(Long id, UserSignInsForm formData);

    /**
     * 删除用户签到记录
     *
     * @param ids 用户签到记录ID，多个以英文逗号(,)分割
     * @return 是否删除成功
     */
    boolean deleteUserSignInss(String ids);

    /**
     * 获取用户签到状态
     *
     * @param userId 用户ID
     * @return 用户签到状态
     */
    UserSignInStatusVO getSignInStatus(Long userId);

    /**
     * 执行签到
     *
     * @param userId 用户ID
     * @return 签到记录
     */
    UserSignInsVO signIn(Long userId);

}
