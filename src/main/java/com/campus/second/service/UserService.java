package com.campus.second.service;

import com.campus.second.dao.UserDao;
import com.campus.second.model.User;

import java.util.List;

/**
 * 用户服务：封装登录校验与用户列表查询。
 * 控制层 Servlet 只负责读取请求参数，不再直接调用 DAO。
 */
public class UserService {

    private final UserDao userDao;

    public UserService() {
        this(new UserDao());
    }

    UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * 校验用户名与密码。
     *
     * @return 校验通过返回用户对象；用户名不存在或密码错误返回 null
     */
    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        User user = userDao.findByUsername(username);
        if (user != null && password.equals(user.getPassword())) {
            return user;
        }
        return null;
    }

    public List<User> listAll() {
        return userDao.listAll();
    }
}