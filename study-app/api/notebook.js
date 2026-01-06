import { request } from '@/utils/request.js'
// debng  

// 获取用户信息
export const getUserProfile = () => request({
	url: '/api/v1/users/profile',
	method: 'get',
})

// 进度填报记录分页列表
export const getProgressPage = (data) => request({
	url: '/api/v1/progress-records/page',
	method: 'get',
	params:data,
})

// 项目管理分页列表
export const sysProjects= (param) => request({
	url: `/api/v1/sys-projects/page`,
	method: 'get',
	params:param,
})

/**
 * 获取项目详情（包含项目负责人ID，不需要权限）
 */
export const getProjectDetail = (projectId) => request({
	url: `/api/v1/sys-projects/${projectId}/detail`,
	method: 'get',
})

/**
 * 项目名片列表
 */
export const sysProjectsList= (param) => request({
	url: `/api/v1/sys-projects/card-list`,
	method: 'get',
	params:param,
})

/**
 * 获取项目统计信息
 */
export const sysProjectsStats= (param) => request({
	url: `/api/v1/sys-projects/stats`,
	method: 'get',
	params:param,
})

// 充电站分页列表
export const chargeStation= (param) => request({
	url: `/api/v1/charge-station/page`,
	method: 'get',
	params:param,
})

/**
 * 通过项目ID查询工序树
 */
export const getWorkProcess= (projectId) => request({
	url: `/api/v1/charge-station/${projectId}/process-tree`,
	method: 'get',
	// params:param,
})

/**
 * 获取项目进度统计
 */
export const getSysProcess= (projectId) => request({
	url: `/api/v1/sys-projects/${projectId}/progress-stats`,
	method: 'get',
})

/**
 * 获取项目工序进度详情
 */
export const getSysProcessDet= (projectId) => request({
	url: `/api/v1/sys-projects/${projectId}/process-details`,
	method: 'get',
})

/**
 * 文件上传
 */
export const pullFiles= (param) => request({
	url: `/api/v1/files`,
	method: 'post',
	params:param,
})

/**
 * 进度填报记录分页列表
 */
export const processRecord= (param) => request({
	url: `/api/v1/progress-images/records-with-images`,
	method: 'get',
	params:param,
})

/**
 * 进度填报记录审批修改
 */
export const updateRecord= (id,data) => request({
	url: `/api/v1/progress-records/${id}/with-images`,
	method: 'put',
	data:data,
})

/**
 * 新增进度填报记录
 */
export const postProcessRecord= (data) => request({
	url: `/api/v1/progress-records/with-images`,
	method: 'post',
	data:data,
})

/**
 * 区域分页列表
 */
export const getProjectArea= (param) => request({
	url: `/api/v1/project-area/page`,
	method: 'get',
	params:param,
})

/**
 * 标段信息分页列表
 */
export const getSysSection= (param) => request({
	url: `/api/v1/sys-section/page`,
	method: 'get',
	params:param,
})


/**
 * 充电站工序计划分页列表
 */
export const stationProcessPlans= (param) => request({
	url: `/api/v1/charge-station-process-plans/page`,
	method: 'get',
	params:param,
})


/**
 * 根据项目ID获取材料产值统计
 */
export const getChargingValue= (stationId) => request({
	url: `/api/v1/charging-material-value/material-stats/project/${stationId}`,
	method: 'get',
})

/**
 * 充电站工序计划分页列表
 */
export const getStationPlan= (param) => request({
	url: `/api/v1/charge-station-process-plans/page`,
	method: 'get',
	params:param,
})

/**
 * 获取充电站工序树统计信息
 */
export const getStationProcess= (param) => request({
	url: `/api/v1/charge-station/process-tree-stats`,
	method: 'get',
	params:param,
})

/**
 * 获取项目工序树统计信息（按项目分组）
 */
export const getStationProProcess= (param) => request({
	url: `/api/v1/charge-station/project-process-tree-stats`,
	method: 'get',
	params:param,
})

/**
 * 充电站材料产值明细分页列表
 */
export const getChaMaterValue= (param) => request({
	url: `/api/v1/charging-material-value/page`,
	method: 'get',
	params:param,
})

/**
 * 巡检类型分页列表
 */
export const getInspectionType= (param) => request({
	url: `/api/v1/inspection-types/page`,
	method: 'get',
	params:param,
})

/**
 * 故障类型分页列表
 */
export const getFaultType= (param) => request({
	url: `/api/v1/fault-types/page`,
	method: 'get',
	params:param,
})

/**
 * 人员分页列表
 */
export const getUserList= (param) => request({
	url: `/api/v1/users/page`,
	method: 'GET',
	params:param,
})

/**
 * 添加巡检项目
 */
export const addMaintenanceRecords= (data) => request({
	url: `/api/v1/maintenance-records`,
	method: 'post',
	data:data,
})

/**
 * 巡检项目列表
 */
export const getMaintenanceRecords= (data) => request({
	url: `/api/v1/maintenance-records/page`,
	method: 'GET',
	params:data,
})

/**
 * 充电桩各个部位信息
 */
export const getChargingParts= (param) => request({
	url: `/api/v1/charging-pile-parts/page`,
	method: 'get',
	params:param,
})


/**
 * 充电桩列表
 */
export const getChargingPartsPage= (param) => request({
	url: `/api/v1/charging-piles/page`,
	method: 'get',
	params:param,
})

/**
 * 巡检项分页列表
 */
export const getInspectionPage= (param) => request({
	url: `/api/v1/inspection-items/page`,
	method: 'get',
	params:param,
})


/**
 * 批量新增巡检记录
 */
export const addInRecordsBatch = (data) => request({
	url: `/api/v1/inspection-records/batch-array`,
	method: 'POST',
	data: data,
})

/**
 * 故障分析统计列表
 */
export const getInRecordStats= (param) => request({
	url: `/api/v1/inspection-records/fault-stats`,
	method: 'get',
	params:param,
})

/**
 * 巡检记录分页列表
 */
export const getInspectionRecordsPage = (param) => request({
	url: `/api/v1/inspection-records/page`,
	method: 'get',
	params: param,
})

/**
 * 获取巡检记录详情
 */
export const getInspectionRecordDetail = (id) => request({
	url: `/api/v1/inspection-records/${id}`,
	method: 'get',
})

/**
 * 更新巡检记录
 */
export const updateInspectionRecord = (id, data) => request({
	url: `/api/v1/inspection-records/${id}`,
	method: 'put',
	data: data,
})

/**
 * 审核巡检记录
 */
export const auditInspectionRecord = (id, data) => request({
	url: `/api/v1/inspection-records/${id}/audit`,
	method: 'put',
	data: data,
})

/**
 * 删除巡检记录
 */
export const deleteInspectionRecord = (ids) => request({
	url: `/api/v1/inspection-records/${ids}`,
	method: 'delete',
})

/**
 * 获取项目统计信息
 */
export const getProjectStats= (param) => request({
	url: `/api/v1/sys-projects/stats`,
	method: 'get',
	params:param,
})