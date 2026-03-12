import request from '@/utils/request'

export default {
  // 获取库存列表
  getList(params: any) {
    return request({
      url: '/v1/inventory',
      method: 'get',
      params
    })
  },
  
  // 新增库存
  add(data: any) {
    return request({
      url: '/v1/inventory',
      method: 'post',
      data
    })
  },
  
  // 修改库存
  update(id: number, data: any) {
    return request({
      url: `/v1/inventory/${id}`,
      method: 'put',
      data
    })
  }
}
