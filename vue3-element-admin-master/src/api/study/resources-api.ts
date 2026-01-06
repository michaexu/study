import request from "@/utils/request";

const RESOURCES_BASE_URL = "/api/v1/resources";

const ResourcesAPI = {
    /** 获取资源分页数据 */
    getPage(queryParams?: ResourcesPageQuery) {
        return request<any, PageResult<ResourcesPageVO[]>>({
            url: `${RESOURCES_BASE_URL}/page`,
            method: "get",
            params: queryParams,
        });
    },
    /**
     * 获取资源表单数据
     *
     * @param id 资源ID
     * @returns 资源表单数据
     */
    getFormData(id: number) {
        return request<any, ResourcesForm>({
            url: `${RESOURCES_BASE_URL}/${id}/form`,
            method: "get",
        });
    },

    /**
     *  添加资源
     *
     *  @param data 资源表单数据
     */
    create(data: ResourcesForm) {
        return request({
            url: `${RESOURCES_BASE_URL}`,
            method: "post",
            data,
        });
    },

    /**
     * 更新资源
     *
     * @param id 资源ID
     * @param data 资源表单数据
     */
     update(id: string, data: ResourcesForm) {
        return request({
            url: `${RESOURCES_BASE_URL}/${id}`,
            method: "put",
            data,
        });
    },

    /**
     * 批量删除资源，多个以英文逗号(,)分割
     *
     * @param ids 资源ID字符串，多个以英文逗号(,)分割
     */
     deleteByIds(ids: string) {
        return request({
            url: `${RESOURCES_BASE_URL}/${ids}`,
            method: "delete",
        });
    },

    /**
     * 批量上传文件
     *
     * @param directoryPath 目录路径
     */
    batchUpload(directoryPath: string) {
        return request<any, string>({
            url: `${RESOURCES_BASE_URL}/batch-upload`,
            method: "post",
            data: {
                directoryPath: directoryPath
            },
        });
    }
}

export default ResourcesAPI;

/** 资源分页查询参数 */
export interface ResourcesPageQuery extends PageQuery {
}

/** 资源表单对象 */
export interface ResourcesForm {
    /** 资源ID */
    id?:  number;
    /** 上传用户ID */
    userId?:  number;
    /** 资源标题 */
    title?:  string;
    /** 资源描述 */
    description?:  string;
    /** 适用年级 */
    grade?:  string;
    /** 科目 */
    subject?:  string;
    /** 教材版本（人教版、北师大版等） */
    version?:  string;
    /** 资源类型（试卷、课件、电子书、手抄报、笔记） */
    type?:  string;
    /** 文件下载地址（直接下载方式） */
    fileUrl?:  string;
    /** 存储类型：1-直接下载，2-百度网盘 */
    storageType?:  number;
    /** 百度网盘分享链接 */
    baiduShareUrl?:  string;
    /** 百度网盘提取码 */
    baiduExtractCode?:  string;
    /** 预览图地址 */
    previewUrl?:  string;
    /** 原始文件名 */
    fileName?:  string;
    /** 文件大小（字节） */
    fileSize?:  number;
    /** 文件类型（pdf、doc、ppt等） */
    fileType?:  string;
    /** 所需积分（0表示免费） */
    pointsRequired?:  number;
    /** 下载次数 */
    downloadCount?:  number;
    /** 点赞数 */
    likeCount?:  number;
    /** 收藏数 */
    favoriteCount?:  number;
    /** 状态：0-下架，1-上架，2-审核中 */
    status?:  number;
    /** 是否推荐：0-否，1-是 */
    isFeatured?:  number;
    /** 创建时间 */
    createdAt?:  Date;
    /** 更新时间 */
    updatedAt?:  Date;
}

/** 资源分页对象 */
export interface ResourcesPageVO {
    /** 资源ID */
    id?: number;
    /** 上传用户ID */
    userId?: number;
    /** 资源标题 */
    title?: string;
    /** 资源描述 */
    description?: string;
    /** 适用年级 */
    grade?: string;
    /** 科目 */
    subject?: string;
    /** 教材版本（人教版、北师大版等） */
    version?: string;
    /** 资源类型（试卷、课件、电子书、手抄报、笔记） */
    type?: string;
    /** 文件下载地址（直接下载方式） */
    fileUrl?: string;
    /** 存储类型：1-直接下载，2-百度网盘 */
    storageType?: number;
    /** 百度网盘分享链接 */
    baiduShareUrl?: string;
    /** 百度网盘提取码 */
    baiduExtractCode?: string;
    /** 预览图地址 */
    previewUrl?: string;
    /** 原始文件名 */
    fileName?: string;
    /** 文件大小（字节） */
    fileSize?: number;
    /** 文件类型（pdf、doc、ppt等） */
    fileType?: string;
    /** 所需积分（0表示免费） */
    pointsRequired?: number;
    /** 下载次数 */
    downloadCount?: number;
    /** 点赞数 */
    likeCount?: number;
    /** 收藏数 */
    favoriteCount?: number;
    /** 状态：0-下架，1-上架，2-审核中 */
    status?: number;
    /** 是否推荐：0-否，1-是 */
    isFeatured?: number;
    /** 创建时间 */
    createdAt?: Date;
    /** 更新时间 */
    updatedAt?: Date;
}
