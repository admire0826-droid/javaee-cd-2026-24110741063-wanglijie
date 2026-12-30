package com.campus.second.service;

import com.campus.second.dao.ProductDao;
import com.campus.second.model.Product;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品服务：封装商品列表查询与新增商品的业务规则。
 * 原分散在 ProductAddServlet 中的默认值与价格校验逻辑下沉到本类，Servlet 只负责收发请求。
 */
public class ProductService {

    public static final String STATUS_ON_SALE = "在售";
    public static final String STATUS_OFF_SHELF = "已下架";
    public static final String DEFAULT_CATEGORY = "其他";
    public static final String DEFAULT_SELLER = "匿名卖家";

    private final ProductDao productDao;

    public ProductService() {
        this(new ProductDao());
    }

    ProductService(ProductDao productDao) {
        this.productDao = productDao;
    }

    public List<Product> listAll() {
        return productDao.listAll();
    }

    /**
     * 新增商品业务规则：
     * 1) 名称、价格、分类、卖家均去首尾空格；
     * 2) 分类留空默认“其他”，卖家留空默认“匿名卖家”；
     * 3) 价格无法解析为数字或为负数时按 0 处理；
     * 4) 新商品状态固定为“在售”。
     */
    public Product addProduct(String name, String priceText, String category, String seller) {
        Product product = new Product();
        product.setName(trim(name));
        product.setPrice(parsePrice(priceText));
        product.setCategory(defaultIfEmpty(trim(category), DEFAULT_CATEGORY));
        product.setSeller(defaultIfEmpty(trim(seller), DEFAULT_SELLER));
        product.setStatus(STATUS_ON_SALE);
        productDao.insert(product);
        return product;
    }

    private static BigDecimal parsePrice(String priceText) {
        if (priceText == null) {
            return BigDecimal.ZERO;
        }
        try {
            BigDecimal price = new BigDecimal(priceText.trim());
            return price.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : price;
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static String defaultIfEmpty(String value, String defaultValue) {
        return value.isEmpty() ? defaultValue : value;
    }
}