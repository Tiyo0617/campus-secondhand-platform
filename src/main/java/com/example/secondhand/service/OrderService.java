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

    // 1. 下单
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(Long shangPH, User buyer) {
        Product product = productMapper.selectById(shangPH);
        if (product == null || !"1".equals(product.getShangPT())) return "商品不存在或已下架";
        if (product.getFaBXH().equals(buyer.getXueH())) return "不能购买自己发布的商品";

        // 建议6：订单号加随机后缀，防止同毫秒撞车
        String dingDH = "DD" + System.currentTimeMillis() + (int)(Math.random()*900+100);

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

        product.setShangPT("3"); // 已成交
        productMapper.updateById(product);
        return "success";
    }

    // 建议4：取消订单（买家本人 + 待付款状态）
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(String dingDH, String xueH) {
        Order order = orderMapper.selectById(dingDH);
        if (order != null && order.getGouMXH().equals(xueH) && "0".equals(order.getDingDT())) {
            order.setDingDT("4"); // 4：已取消
            orderMapper.updateById(order);

            // 恢复商品在售状态
            Product product = productMapper.selectById(order.getShangPH());
            // 关键提醒：只有当前状态是 3（已成交）才改回 1（在售）
            // 防止卖家在待付款期间主动下架了商品，结果买家一取消，商品被强行上架
            if (product != null && "3".equals(product.getShangPT())) {
                product.setShangPT("1");
                productMapper.updateById(product);
            }
            return true;
        }
        return false;
    }

    // 2. 支付
    public boolean payOrder(String dingDH, String xueH) {
        Order order = orderMapper.selectById(dingDH);
        if (order != null && order.getGouMXH().equals(xueH) && "0".equals(order.getDingDT())) {
            order.setDingDT("1");
            orderMapper.updateById(order);
            return true;
        }
        return false;
    }

    // 3. 发货
    public boolean shipOrder(String dingDH, String xueH) {
        Order order = orderMapper.selectById(dingDH);
        if (order != null && order.getXiaoSXH().equals(xueH) && "1".equals(order.getDingDT())) {
            order.setDingDT("2");
            orderMapper.updateById(order);
            return true;
        }
        return false;
    }

    // 4. 确认收货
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