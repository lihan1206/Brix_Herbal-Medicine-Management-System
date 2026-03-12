import request from '@/utils/request'

export default {
  // 获取商户列表
  getList(params?: any) {
    return request({
      url: '/v1/merchant',
      method: 'get',
      params
    })
  },
  
  // 新增商户
  add(data: any) {
    return request({
      url: '/v1/merchant',
      method: 'post',
      data
    })
  },
  
  // 审核商户
  audit(id: number, data: any) {
    return request({
      url: `/v1/merchant/${id}/audit`,
      method: 'put',
      data
    })
  },

  // 修改商户
  update(id: number, data: any) {
    return request({
      url: `/v1/merchant/${id}`,
      method: 'put',
      data
    })
  },

  // 删除商户
  delete(id: number) {
    return request({
      url: `/v1/merchant/${id}`,
      method: 'delete'
    })
  }
}
