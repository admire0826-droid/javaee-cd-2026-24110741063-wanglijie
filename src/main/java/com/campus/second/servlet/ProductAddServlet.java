package com.campus.second.servlet;

import com.campus.second.service.ProductService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 新增商品（FR-05）：Servlet 只读取表单参数并调用 ProductService，
 * 默认值（分类/卖家）与价格容错规则统一封装在 Service 层。
 */
public class ProductAddServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final ProductService productService = new ProductService();

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        req.setCharacterEncoding("UTF-8");
        productService.addProduct(
                req.getParameter("name"),
                req.getParameter("price"),
                req.getParameter("category"),
                req.getParameter("seller"));
        resp.sendRedirect(req.getContextPath() + "/product/list");
    }
}