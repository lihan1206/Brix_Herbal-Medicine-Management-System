import request from '@/utils/request'

export default {
  // 获取药材追溯记录
  getList(medicineId: number) {
    return request({
      url: `/v1/trace/${medicineId}`,
      method: 'get'
    })
  },
  
  // 新增追溯记录
  add(data: any) {
    return request({
      url: '/v1/trace',
      method: 'post',
      data
    })
  }
}
