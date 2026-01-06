import request from "@/utils/request";

const USERSIGNINS_BASE_URL = "/api/v1/user-sign-ins";

const UserSignInsAPI = {
    /** 获取用户签到记录分页数据 */
    getPage(queryParams?: UserSignInsPageQuery) {
        return request<any, PageResult<UserSignInsPageVO[]>>({
            url: `${USERSIGNINS_BASE_URL}/page`,
            method: "get",
            params: queryParams,
        });
    },
    /**
     * 获取用户签到记录表单数据
     *
     * @param id 用户签到记录ID
     * @returns 用户签到记录表单数据
     */
    getFormData(id: number) {
        return request<any, UserSignInsForm>({
            url: `${USERSIGNINS_BASE_URL}/${id}/form`,
            method: "get",
        });
    },

    /**
     *  添加用户签到记录
     *
     *  @param data 用户签到记录表单数据
     */
    create(data: UserSignInsForm) {
        return request({
            url: `${USERSIGNINS_BASE_URL}`,
            method: "post",
            data,
        });
    },

    /**
     * 更新用户签到记录
     *
     * @param id 用户签到记录ID
     * @param data 用户签到记录表单数据
     */
     update(id: string, data: UserSignInsForm) {
        return request({
            url: `${USERSIGNINS_BASE_URL}/${id}`,
            method: "put",
            data,
        });
    },

    /**
     * 批量删除用户签到记录，多个以英文逗号(,)分割
     *
     * @param ids 用户签到记录ID字符串，多个以英文逗号(,)分割
     */
     deleteByIds(ids: string) {
        return request({
            url: `${USERSIGNINS_BASE_URL}/${ids}`,
            method: "delete",
        });
    }
}

export default UserSignInsAPI;

/** 用户签到记录分页查询参数 */
export interface UserSignInsPageQuery extends PageQuery {
}

/** 用户签到记录表单对象 */
export interface UserSignInsForm {
    /** 签到ID */
    id?:  number;
    /** 用户ID */
    userId?:  number;
    /** 签到日期 */
    signDate?:  Date;
    /** 连续签到天数 */
    continuousDays?:  number;
    /** 获得的积分奖励 */
    pointsReward?:  number;
    /** 签到时间 */
    createTime?:  Date;
}

/** 用户签到记录分页对象 */
export interface UserSignInsPageVO {
    /** 签到ID */
    id?: number;
    /** 用户ID */
    userId?: number;
    /** 签到日期 */
    signDate?: Date;
    /** 连续签到天数 */
    continuousDays?: number;
    /** 获得的积分奖励 */
    pointsReward?: number;
    /** 签到时间 */
    createTime?: Date;
}
