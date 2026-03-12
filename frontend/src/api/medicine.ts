import request from '@/utils/request'

export default {
  // 获取药材列表
  getList(params: any) {
    return request({
      url: '/v1/medicine',
      method: 'get',
      params
    })
  },
  
  // 新增药材
  add(data: any) {
    return request({
      url: '/v1/medicine',
      method: 'post',
      data
    })
  },
  
  // 修改药材
  update(id: number, data: any) {
    return request({
      url: `/v1/medicine/${id}`,
      method: 'put',
      data
    })
  },

  // 删除药材
  delete(id: number) {
    return request({
      url: `/v1/medicine/${id}`,
      method: 'delete'
    })
  }
}
