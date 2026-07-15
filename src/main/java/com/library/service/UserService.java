package com.library.service;

import com.library.entity.User;

public interface UserService {

    /**
     * 用户注册（BCrypt加密密码）
     */
    boolean register(String username, String password);

    /**
     * 用户登录验证
     * @return 验证成功返回User对象，失败返回null
     */
    User login(String username, String password);

    /**
     * 根据ID查找用户
     */
    User findById(Long id);
}
