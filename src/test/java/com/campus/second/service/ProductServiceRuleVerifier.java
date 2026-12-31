package com.campus.second.service;

import com.campus.second.model.Product;
import com.campus.second.util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 商品新增业务规则验证程序（FR-05，无需 JUnit，直接运行 main 方法）。
 *
 * <p>对应第 11 次检查意见“商品价格校验逻辑与需求文档不一致”：按需求文档 FR-05 第 4 条
 * “价格非法（无法解析为数字）→ 按 0 处理；价格为负数 → 按 0 处理”采用“修改代码按需求自动修正”方案，
 * 补充本验证程序对 ProductService.addProduct 的规则逐条断言（不返回 400/500）：</p>
 * <ul>
 *   <li>P-01 负数价格（-12.50）→ 修正为 0.00；</li>
 *   <li>P-02 非数字价格（abc）→ 修正为 0.00；</li>
 *   <li>P-03 空白价格 → 修正为 0.00；</li>
 *   <li>P-04 正常价格“ 12.50 ”→ 去空格后 12.50；</li>
 *   <li>P-05 分类、卖家留空 → 默认“其他”“匿名卖家”，新商品状态固定“在售”；</li>
 *   <li>P-06 参数为 null → 默认值兜底，不抛异常；</li>
 *   <li>P-07 名称/分类/卖家首尾空格被去除后入库。</li>
 * </ul>
 *
 * <p>运行示例：{@code java -cp target/classes;target/test-classes;... com.campus.second.service.ProductServiceRuleVerifier "jdbc:mysql://127.0.0.1:3306/zz_verify_rules?..."}</p>
 */
public class ProductServiceRuleVerifier {

    private static final String PREFIX = "规则验证商品-";
    private static int failures = 0;

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            System.setProperty("campus.jdbc.url", args[0]);
        }
        System.out.println("== ProductServiceRuleVerifier：FR-05 新增商品价格与默认值规则验证 ==");
        try {
            cleanup();
            ProductService service = new ProductService();

            System.out.println("-- P-01 负数价格自动修正为 0 --");
            Product p1 = service.addProduct(" " + PREFIX + "负数价格 ", " -12.50 ", " 数码 ", " 张三 ");
            Product db1 = queryByName(PREFIX + "负数价格");
            System.out.println("  返回价格=" + p1.getPrice() + "，回查数据库=" + describe(db1));
            check("P-01 返回对象价格为 0", isZero(p1.getPrice()));
            check("P-01 落库价格为 0.00", db1 != null && isZero(db1.getPrice()));
            check("P-01 名称/分类/卖家去首尾空格", db1 != null && (PREFIX + "负数价格").equals(db1.getName())
                    && "数码".equals(db1.getCategory()) && "张三".equals(db1.getSeller()));
            check("P-01 新商品状态为在售", db1 != null && ProductService.STATUS_ON_SALE.equals(db1.getStatus()));

            System.out.println("-- P-02 非数字价格自动修正为 0 --");
            Product p2 = service.addProduct(PREFIX + "非数字", "abc", "书籍", "李四");
            Product db2 = queryByName(PREFIX + "非数字");
            System.out.println("  返回价格=" + p2.getPrice() + "，回查数据库=" + describe(db2));
            check("P-02 非数字价格按 0 处理（不返回 400/500）", db2 != null && isZero(db2.getPrice()));

            System.out.println("-- P-03 空白价格按 0 处理 --");
            service.addProduct(PREFIX + "空白价格", "   ", "生活", "王五");
            Product db3 = queryByName(PREFIX + "空白价格");
            System.out.println("  回查数据库=" + describe(db3));
            check("P-03 空白价格按 0 处理", db3 != null && isZero(db3.getPrice()));

            System.out.println("-- P-04 正常价格保留两位小数 --");
            service.addProduct(PREFIX + "正常价格", " 12.50 ", "数码", "赵六");
            Product db4 = queryByName(PREFIX + "正常价格");
            System.out.println("  回查数据库=" + describe(db4));
            check("P-04 正常价格 12.50 入库", db4 != null && db4.getPrice() != null
                    && db4.getPrice().compareTo(new BigDecimal("12.50")) == 0);

            System.out.println("-- P-05 分类/卖家留空使用默认值 --");
            service.addProduct(PREFIX + "默认值", "8", "", "");
            Product db5 = queryByName(PREFIX + "默认值");
            System.out.println("  回查数据库=" + describe(db5));
            check("P-05 空分类→其他、空卖家→匿名卖家、状态→在售", db5 != null
                    && ProductService.DEFAULT_CATEGORY.equals(db5.getCategory())
                    && ProductService.DEFAULT_SELLER.equals(db5.getSeller())
                    && ProductService.STATUS_ON_SALE.equals(db5.getStatus()));

            System.out.println("-- P-06 参数为 null 时默认值兜底 --");
            Product p6 = service.addProduct(PREFIX + "空参数", null, null, null);
            Product db6 = queryByName(PREFIX + "空参数");
            System.out.println("  返回=" + p6.getPrice() + "/" + p6.getCategory() + "/" + p6.getSeller()
                    + "，回查数据库=" + describe(db6));
            check("P-06 null 价格→0、null 分类→其他、null 卖家→匿名卖家", db6 != null
                    && isZero(db6.getPrice())
                    && ProductService.DEFAULT_CATEGORY.equals(db6.getCategory())
                    && ProductService.DEFAULT_SELLER.equals(db6.getSeller()));
        } finally {
            cleanup();
        }
        if (failures == 0) {
            System.out.println("RESULT: ALL PASSED");
        } else {
            System.out.println("RESULT: FAILED (" + failures + ")");
            System.exit(1);
        }
    }

    private static boolean isZero(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) == 0;
    }

    private static String describe(Product p) {
        if (p == null) {
            return "null";
        }
        return "name=" + p.getName() + ", price=" + p.getPrice() + ", category=" + p.getCategory()
                + ", seller=" + p.getSeller() + ", status=" + p.getStatus();
    }

    private static Product queryByName(String name) throws SQLException {
        String sql = "SELECT id, name, price, category, seller, status FROM products WHERE name = ? ORDER BY id DESC LIMIT 1";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Product p = new Product();
                    p.setId(rs.getLong("id"));
                    p.setName(rs.getString("name"));
                    p.setPrice(rs.getBigDecimal("price"));
                    p.setCategory(rs.getString("category"));
                    p.setSeller(rs.getString("seller"));
                    p.setStatus(rs.getString("status"));
                    return p;
                }
            }
        }
        return null;
    }

    private static void cleanup() {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE name LIKE ?")) {
            ps.setString(1, PREFIX + "%");
            int deleted = ps.executeUpdate();
            if (deleted > 0) {
                System.out.println("已清理规则验证临时商品 " + deleted + " 条");
            }
        } catch (SQLException e) {
            System.out.println("清理规则验证临时商品失败: " + e.getMessage());
        }
    }

    private static void check(String name, boolean passed) {
        System.out.println("  [" + (passed ? "PASS" : "FAIL") + "] " + name);
        if (!passed) {
            failures++;
        }
    }
}
