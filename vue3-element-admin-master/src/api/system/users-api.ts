import request from "@/utils/request";

const USERS_BASE_URL = "/api/v1/users";

const UsersAPI = {
    /** 获取小程序用户表分页数据 */
    getPage(queryParams?: UsersPageQuery) {
        return request<any, PageResult<UsersPageVO[]>>({
            url: `${USERS_BASE_URL}/page`,
            method: "get",
            params: queryParams,
        });
    },
    /**
     * 获取小程序用户表表单数据
     *
     * @param id 小程序用户表ID
     * @returns 小程序用户表表单数据
     */
    getFormData(id: number) {
        return request<any, UsersForm>({
            url: `${USERS_BASE_URL}/${id}/form`,
            method: "get",
        });
    },

    /**
     *  添加小程序用户表
     *
     *  @param data 小程序用户表表单数据
     */
    create(data: UsersForm) {
        return request({
            url: `${USERS_BASE_URL}`,
            method: "post",
            data,
        });
    },

    /**
     * 更新小程序用户表
     *
     * @param id 小程序用户表ID
     * @param data 小程序用户表表单数据
     */
     update(id: string, data: UsersForm) {
        return request({
            url: `${USERS_BASE_URL}/${id}`,
            method: "put",
            data,
        });
    },

    /**
     * 批量删除小程序用户表，多个以英文逗号(,)分割
     *
     * @param ids 小程序用户表ID字符串，多个以英文逗号(,)分割
     */
     deleteByIds(ids: string) {
        return request({
            url: `${USERS_BASE_URL}/${ids}`,
            method: "delete",
        });
    }
}

export default UsersAPI;

/** 小程序用户表分页查询参数 */
export interface UsersPageQuery extends PageQuery {
    /** 用户ID */
    id?: number;
    /** 微信OpenID */
    openid?: string;
    /** 微信UnionID */
    unionid?: string;
    /** 用户名/昵称 */
    username?: string;
    /** 手机号 */
    phone?: string;
}

/** 小程序用户表表单对象 */
export interface UsersForm {
    /** 年级（一年级-六年级） */
    grade?:  string;
    /** 手机号 */
    phone?:  string;
    /** 角色：1-普通用户，2-管理员 */
    role?:  number;
    /** 学习能量点（积分） */
    points?:  number;
    /** 总贡献量（上传资源数） */
    totalContributions?:  number;
    /** 状态：0-禁用，1-正常 */
    status?:  number;
    /** 最后登录时间 */
    lastLoginAt?:  Date;
    /** 创建时间 */
    createdAt?:  Date;
    /** 更新时间 */
    updatedAt?:  Date;
}

/** 小程序用户表分页对象 */
export interface UsersPageVO {
    /** 用户ID */
    id?: number;
    /** 微信OpenID */
    openid?: string;
    /** 微信UnionID */
    unionid?: string;
    /** 用户名/昵称 */
    username?: string;
    /** 头像URL */
    avatar?: string;
    /** 年级（一年级-六年级） */
    grade?: string;
    /** 手机号 */
    phone?: string;
    /** 邮箱 */
    email?: string;
    /** 角色：1-普通用户，2-管理员 */
    role?: number;
    /** 学习能量点（积分） */
    points?: number;
    /** 总贡献量（上传资源数） */
    totalContributions?: number;
    /** 状态：0-禁用，1-正常 */
    status?: number;
    /** 最后登录时间 */
    lastLoginAt?: Date;
    /** 创建时间 */
    createdAt?: Date;
    /** 更新时间 */
    updatedAt?: Date;
}
