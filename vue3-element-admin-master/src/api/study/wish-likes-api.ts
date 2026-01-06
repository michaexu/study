import request from "@/utils/request";

const WISHLIKES_BASE_URL = "/api/v1/wish-likes";

const WishLikesAPI = {
    /** 获取愿望点赞分页数据 */
    getPage(queryParams?: WishLikesPageQuery) {
        return request<any, PageResult<WishLikesPageVO[]>>({
            url: `${WISHLIKES_BASE_URL}/page`,
            method: "get",
            params: queryParams,
        });
    },
    /**
     * 获取愿望点赞表单数据
     *
     * @param id 愿望点赞ID
     * @returns 愿望点赞表单数据
     */
    getFormData(id: number) {
        return request<any, WishLikesForm>({
            url: `${WISHLIKES_BASE_URL}/${id}/form`,
            method: "get",
        });
    },

    /**
     *  添加愿望点赞
     *
     *  @param data 愿望点赞表单数据
     */
    create(data: WishLikesForm) {
        return request({
            url: `${WISHLIKES_BASE_URL}`,
            method: "post",
            data,
        });
    },

    /**
     * 更新愿望点赞
     *
     * @param id 愿望点赞ID
     * @param data 愿望点赞表单数据
     */
     update(id: string, data: WishLikesForm) {
        return request({
            url: `${WISHLIKES_BASE_URL}/${id}`,
            method: "put",
            data,
        });
    },

    /**
     * 批量删除愿望点赞，多个以英文逗号(,)分割
     *
     * @param ids 愿望点赞ID字符串，多个以英文逗号(,)分割
     */
     deleteByIds(ids: string) {
        return request({
            url: `${WISHLIKES_BASE_URL}/${ids}`,
            method: "delete",
        });
    }
}

export default WishLikesAPI;

/** 愿望点赞分页查询参数 */
export interface WishLikesPageQuery extends PageQuery {
}

/** 愿望点赞表单对象 */
export interface WishLikesForm {
    /** 点赞ID */
    id?:  number;
    /** 愿望ID */
    wishId?:  number;
    /** 点赞用户ID */
    userId?:  number;
    /** 点赞时间 */
    createdAt?:  Date;
}

/** 愿望点赞分页对象 */
export interface WishLikesPageVO {
    /** 点赞ID */
    id?: number;
    /** 愿望ID */
    wishId?: number;
    /** 点赞用户ID */
    userId?: number;
    /** 点赞时间 */
    createdAt?: Date;
}
