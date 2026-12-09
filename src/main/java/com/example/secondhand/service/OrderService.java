package com.example.secondhand.service;

import com.example.secondhand.entity.Order;
import com.example.secondhand.entity.Product;
import com.example.secondhand.entity.User;
import com.example.secondhand.mapper.OrderMapper;
import com.example.secondhand.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private ProductMapper productMapper;

    // 1. 下单（解决状态校验+事务+越权）
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(Long shangPH, User buyer) {
        Product product = productMapper.selectById(shangPH);
        
        // 状态校验：A03 下架商品无法下单
        if (product == null || !"1".equals(product.getShangPT())) {
            return "商品不存在或已下架";
        }
        // 归属校验
        if (product.getFaBXH().equals(buyer.getXueH())) {
            return "不能购买自己发布的商品";
        }

        // 生成订单
        String dingDH = "DD" + System.currentTimeMillis();
        Order order = new Order();
        order.setDingDH(dingDH);
        order.setShangPH(shangPH);
        order.setGouMXH(buyer.getXueH());
        order.setXiaoSXH(product.getFaBXH());
        order.setJiaoYFS(product.getJiaoYFS());
        order.setChengJJ(product.getShouJ());
        order.setDingDT("0"); // 待付款
        order.setChuangJSJ(new Date());
        orderMapper.insert(order);

        // 锁死商品
        product.setShangPT("3"); // 已成交
        productMapper.updateById(product);
        
        return "success";
    }

    // 2. 支付（校验买家身份）
    public boolean payOrder(String dingDH, String xueH) {
        Order order = orderMapper.selectById(dingDH);
        if (order != null && order.getGouMXH().equals(xueH) && "0".equals(order.getDingDT())) {
            order.setDingDT("1");
            orderMapper.updateById(order);
            return true;
        }
        return false;
    }

    // 3. 发货（校验卖家身份）
    public boolean shipOrder(String dingDH, String xueH) {
        Order order = orderMapper.selectById(dingDH);
        if (order != null && order.getXiaoSXH().equals(xueH) && "1".equals(order.getDingDT())) {
            order.setDingDT("2");
            orderMapper.updateById(order);
            return true;
        }
        return false;
    }

    // 4. 确认收货（校验买家身份）
    public boolean confirmReceive(String dingDH, String xueH) {
        Order order = orderMapper.selectById(dingDH);
        if (order != null && order.getGouMXH().equals(xueH) && "2".equals(order.getDingDT())) {
            order.setDingDT("3");
            orderMapper.updateById(order);
            return true;
        }
        return false;
    }
}