import request from "@/utils/request";

const WISHES_BASE_URL = "/api/v1/wishes";

const WishesAPI = {
    /** 获取愿望分页数据 */
    getPage(queryParams?: WishesPageQuery) {
        return request<any, PageResult<WishesPageVO[]>>({
            url: `${WISHES_BASE_URL}/page`,
            method: "get",
            params: queryParams,
        });
    },
    /**
     * 获取愿望表单数据
     *
     * @param id 愿望ID
     * @returns 愿望表单数据
     */
    getFormData(id: number) {
        return request<any, WishesForm>({
            url: `${WISHES_BASE_URL}/${id}/form`,
            method: "get",
        });
    },

    /**
     *  添加愿望
     *
     *  @param data 愿望表单数据
     */
    create(data: WishesForm) {
        return request({
            url: `${WISHES_BASE_URL}`,
            method: "post",
            data,
        });
    },

    /**
     * 更新愿望
     *
     * @param id 愿望ID
     * @param data 愿望表单数据
     */
     update(id: string, data: WishesForm) {
        return request({
            url: `${WISHES_BASE_URL}/${id}`,
            method: "put",
            data,
        });
    },

    /**
     * 批量删除愿望，多个以英文逗号(,)分割
     *
     * @param ids 愿望ID字符串，多个以英文逗号(,)分割
     */
     deleteByIds(ids: string) {
        return request({
            url: `${WISHES_BASE_URL}/${ids}`,
            method: "delete",
        });
    }
}

export default WishesAPI;

/** 愿望分页查询参数 */
export interface WishesPageQuery extends PageQuery {
}

/** 愿望表单对象 */
export interface WishesForm {
    /** 愿望ID */
    id?:  number;
    /** 发布用户ID */
    userId?:  number;
    /** 愿望标题 */
    title?:  string;
    /** 愿望描述 */
    description?:  string;
    /** 年级 */
    grade?:  string;
    /** 科目 */
    subject?:  string;
    /** 点赞数 */
    likes?:  number;
    /** 目标点赞数 */
    targetLikes?:  number;
    /** 评论数 */
    commentCount?:  number;
    /** 状态：active-进行中，met-已达成，closed-已关闭 */
    status?:  string;
    /** 创建时间 */
    createdAt?:  Date;
    /** 更新时间 */
    updatedAt?:  Date;
}

/** 愿望分页对象 */
export interface WishesPageVO {
    /** 愿望ID */
    id?: number;
    /** 发布用户ID */
    userId?: number;
    /** 愿望标题 */
    title?: string;
    /** 愿望描述 */
    description?: string;
    /** 年级 */
    grade?: string;
    /** 科目 */
    subject?: string;
    /** 点赞数 */
    likes?: number;
    /** 目标点赞数 */
    targetLikes?: number;
    /** 评论数 */
    commentCount?: number;
    /** 状态：active-进行中，met-已达成，closed-已关闭 */
    status?: string;
    /** 创建时间 */
    createdAt?: Date;
    /** 更新时间 */
    updatedAt?: Date;
}
