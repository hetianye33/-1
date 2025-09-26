import request from './request'

// 获取验证码
export const getCaptcha = () => {
  return request({
    url: '/pure-captcha/generate',
    method: 'get'
  })
}

// 用户登录
export const login = (data: { userName: string; password: string; captchaId: string; captchaCode: string }) => {
  return request({
    url: '/pure-captcha/login',
    method: 'post',
    data
  })
}

// 用户注册
export const register = (data: any) => {
  return request({
    url: '/pure-captcha/register',
    method: 'post',
    data
  })
}

// 获取用户列表
export const getUserList = (params: any) => {
  return request({
    url: '/pure-captcha/user-list',
    method: 'get',
    params
  })
}

// 获取用户详情
export const getUserById = (id: number) => {
  return request({
    url: `/pure-captcha/user/${id}`,
    method: 'get'
  })
}

// 更新用户信息
export const updateUser = (id: number, data: any) => {
  return request({
    url: `/pure-captcha/user/${id}`,
    method: 'put',
    data
  })
}

// 删除用户
export const deleteUser = (id: number) => {
  return request({
    url: `/pure-captcha/user/${id}`,
    method: 'delete'
  })
}

// 修改密码
export const changePassword = (data: any) => {
  return request({
    url: '/user/changePassword',
    method: 'post',
    data
  })
}
