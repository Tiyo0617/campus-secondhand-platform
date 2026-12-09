package com.example.secondhand;

import com.example.secondhand.entity.FenLB;
import com.example.secondhand.entity.Product;
import com.example.secondhand.entity.User;
import com.example.secondhand.mapper.FenLBMapper;
import com.example.secondhand.mapper.ProductMapper;
import com.example.secondhand.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional // 建议7：测试结束后自动回滚，不污染数据库
public class OrderServiceTest {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private FenLBMapper fenLBMapper;

    @Test
    public void testCreateOrderWithOffShelfProduct() {
        // 建议7：先查一条真实的分类出来，防止外键报错
        List<FenLB> categories = fenLBMapper.selectList(null);
        Long validFenLH = categories.isEmpty() ? 1L : categories.get(0).getFenLH();

        // 1. 构造已下架商品
        Product p = new Product();
        p.setShangPMC("测试下架商品");
        p.setShangPT("2"); 
        p.setFaBXH("20230001");
        p.setFenLH(validFenLH); 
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

        // 4. 断言
        assertEquals("商品不存在或已下架", result);
        // 因为加了 @Transactional，这里不需要手动 delete 了
    }
}