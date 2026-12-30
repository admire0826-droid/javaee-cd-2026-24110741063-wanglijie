package com.campus.second.service;

import com.campus.second.dao.OrderDao;
import com.campus.second.model.Order;

import java.util.List;

/** 订单服务：封装订单列表查询。 */
public class OrderService {

    private final OrderDao orderDao;

    public OrderService() {
        this(new OrderDao());
    }

    OrderService(OrderDao orderDao) {
        this.orderDao = orderDao;
    }

    public List<Order> listAll() {
        return orderDao.listAll();
    }
}