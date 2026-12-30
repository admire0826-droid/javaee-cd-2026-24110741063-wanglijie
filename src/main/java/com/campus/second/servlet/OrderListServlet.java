package com.campus.second.servlet;

import com.campus.second.service.OrderService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 订单列表（FR-06）。 */
public class OrderListServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final OrderService orderService = new OrderService();

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        req.setAttribute("orders", orderService.listAll());
        req.getRequestDispatcher("/order/list.jsp").forward(req, resp);
    }
}