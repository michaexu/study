import request from "@/utils/request";

const WISHCOMMENTS_BASE_URL = "/api/v1/wish-comments";

const WishCommentsAPI = {
    /** 获取愿望评论分页数据 */
    getPage(queryParams?: WishCommentsPageQuery) {
        return request<any, PageResult<WishCommentsPageVO[]>>({
            url: `${WISHCOMMENTS_BASE_URL}/page`,
            method: "get",
            params: queryParams,
        });
    },
    /**
     * 获取愿望评论表单数据
     *
     * @param id 愿望评论ID
     * @returns 愿望评论表单数据
     */
    getFormData(id: number) {
        return request<any, WishCommentsForm>({
            url: `${WISHCOMMENTS_BASE_URL}/${id}/form`,
            method: "get",
        });
    },

    /**
     *  添加愿望评论
     *
     *  @param data 愿望评论表单数据
     */
    create(data: WishCommentsForm) {
        return request({
            url: `${WISHCOMMENTS_BASE_URL}`,
            method: "post",
            data,
        });
    },

    /**
     * 更新愿望评论
     *
     * @param id 愿望评论ID
     * @param data 愿望评论表单数据
     */
     update(id: string, data: WishCommentsForm) {
        return request({
            url: `${WISHCOMMENTS_BASE_URL}/${id}`,
            method: "put",
            data,
        });
    },

    /**
     * 批量删除愿望评论，多个以英文逗号(,)分割
     *
     * @param ids 愿望评论ID字符串，多个以英文逗号(,)分割
     */
     deleteByIds(ids: string) {
        return request({
            url: `${WISHCOMMENTS_BASE_URL}/${ids}`,
            method: "delete",
        });
    }
}

export default WishCommentsAPI;

/** 愿望评论分页查询参数 */
export interface WishCommentsPageQuery extends PageQuery {
}

/** 愿望评论表单对象 */
export interface WishCommentsForm {
    /** 评论ID */
    id?:  number;
    /** 愿望ID */
    wishId?:  number;
    /** 评论用户ID */
    userId?:  number;
    /** 父评论ID（用于回复） */
    parentId?:  number;
    /** 评论内容 */
    content?:  string;
    /** 状态：0-删除，1-正常 */
    status?:  number;
    /** 创建时间 */
    createdAt?:  Date;
    /** 更新时间 */
    updatedAt?:  Date;
}

/** 愿望评论分页对象 */
export interface WishCommentsPageVO {
    /** 评论ID */
    id?: number;
    /** 愿望ID */
    wishId?: number;
    /** 评论用户ID */
    userId?: number;
    /** 父评论ID（用于回复） */
    parentId?: number;
    /** 评论内容 */
    content?: string;
    /** 状态：0-删除，1-正常 */
    status?: number;
    /** 创建时间 */
    createdAt?: Date;
    /** 更新时间 */
    updatedAt?: Date;
}
