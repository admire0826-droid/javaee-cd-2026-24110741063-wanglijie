package com.campus.second.servlet;

import com.campus.second.dao.ProductDao;
import com.campus.second.model.Product;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

public class ProductAddServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String name = trim(req.getParameter("name"));
        String priceText = trim(req.getParameter("price"));
        String category = trim(req.getParameter("category"));
        String seller = trim(req.getParameter("seller"));

        Product p = new Product();
        p.setName(name);
        p.setCategory(category.isEmpty() ? "其他" : category);
        p.setSeller(seller.isEmpty() ? "匿名卖家" : seller);
        try {
            BigDecimal price;
            try {
                price = new BigDecimal(priceText);
            } catch (Exception e) {
                price = BigDecimal.ZERO;
            }
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                price = BigDecimal.ZERO;
            }
            p.setPrice(price);
            new ProductDao().insert(p);
            resp.sendRedirect(req.getContextPath() + "/product/list");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}