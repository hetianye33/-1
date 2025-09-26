import request from './request'

// 获取用户权限菜单
export const getUserMenus = (userId?: number) => {
  return request({
    url: '/pure-captcha/user-menus',
    method: 'get',
    params: { userId }
  })
}

// 获取权限列表
export const getPermissions = () => {
  return request({
    url: '/pure-captcha/permissions',
    method: 'get'
  })
}

// 获取角色列表
export const getRoles = () => {
  return request({
    url: '/pure-captcha/roles',
    method: 'get'
  })
}

// 创建角色
export const createRole = (data: any) => {
  return request({
    url: '/pure-captcha/roles',
    method: 'post',
    data
  })
}

// 更新角色
export const updateRole = (id: number, data: any) => {
  return request({
    url: `/pure-captcha/roles/${id}`,
    method: 'put',
    data
  })
}

// 删除角色
export const deleteRole = (id: number) => {
  return request({
    url: `/pure-captcha/roles/${id}`,
    method: 'delete'
  })
}

// 获取角色权限
export const getRolePermissions = (roleId: number) => {
  return request({
    url: `/pure-captcha/roles/${roleId}/permissions`,
    method: 'get'
  })
}

// 分配角色权限
export const assignRolePermissions = (roleId: number, permissionIds: number[]) => {
  return request({
    url: `/pure-captcha/roles/${roleId}/permissions`,
    method: 'post',
    data: { permissionIds }
  })
}

// 获取用户角色
export const getUserRoles = (userId: number) => {
  return request({
    url: `/pure-captcha/users/${userId}/roles`,
    method: 'get'
  })
}

// 分配用户角色
export const assignUserRoles = (userId: number, roleIds: number[]) => {
  return request({
    url: `/pure-captcha/users/${userId}/roles`,
    method: 'post',
    data: { roleIds }
  })
}
