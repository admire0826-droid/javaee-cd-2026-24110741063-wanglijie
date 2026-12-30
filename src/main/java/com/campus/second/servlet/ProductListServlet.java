package com.campus.second.servlet;

import com.campus.second.service.ProductService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 商品列表（FR-04）。 */
public class ProductListServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final ProductService productService = new ProductService();

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        req.setAttribute("products", productService.listAll());
        req.getRequestDispatcher("/product/list.jsp").forward(req, resp);
    }
}