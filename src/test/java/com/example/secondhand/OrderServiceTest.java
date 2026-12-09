package com.example.secondhand;

import com.example.secondhand.entity.Product;
import com.example.secondhand.entity.User;
import com.example.secondhand.mapper.ProductMapper;
import com.example.secondhand.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

// 注意这一行，必须加上 static 才能直接用 assertEquals
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class OrderServiceTest {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private ProductMapper productMapper;

    @Test
    public void testCreateOrderWithOffShelfProduct() {
        // 1. 构造一个已下架的完整商品（填补必填字段，防止数据库报错）
        Product p = new Product();
        p.setShangPMC("测试下架商品");
        p.setShangPT("2"); // 2代表已下架
        p.setFaBXH("20230001");
        p.setFenLH(1L); // 随便给个分类号
        p.setShouJ(new BigDecimal("99.00"));
        p.setJiaoYFS("1");
        p.setChengS("全新");
        p.setJiaoFFS("1");
        productMapper.insert(p);

        // 2. 构造买家
        User buyer = new User();
        buyer.setXueH("20230002");

        // 3. 尝试下单
        String result = orderService.createOrder(p.getShangPH(), buyer);

        // 4. 断言：应该返回失败提示，不能生成订单
        assertEquals("商品不存在或已下架", result);
        
        // 清理测试数据
        productMapper.deleteById(p.getShangPH());
    }
}