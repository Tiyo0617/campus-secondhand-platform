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

    @Autowired private OrderMapper orderMapper;
    @Autowired private ProductMapper productMapper;

    @Transactional(rollbackFor = Exception.class)
    public String createOrder(Long shangPH, User buyer) {
        Product product = productMapper.selectById(shangPH);
        if (product == null || !"1".equals(product.getShangPT())) return "商品不存在或已下架";
        if (product.getFaBXH().equals(buyer.getXueH())) return "不能购买自己发布的商品";

        String dingDH = "DD" + System.currentTimeMillis() + (int)(Math.random()*900+100);

        Order order = new Order();
        order.setDingDH(dingDH);
        order.setShangPH(shangPH);
        order.setGouMXH(buyer.getXueH());
        order.setXiaoSXH(product.getFaBXH());
        order.setJiaoYFS(product.getJiaoYFS());
        order.setChengJJ(product.getShouJ());
        order.setDingDT("0");
        order.setChuangJSJ(new Date());
        orderMapper.insert(order);

        product.setShangPT("3");
        productMapper.updateById(product);
        return "success";
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(String dingDH, String xueH) {
        Order order = orderMapper.selectById(dingDH);
        if (order != null && order.getGouMXH().equals(xueH) && "0".equals(order.getDingDT())) {
            order.setDingDT("4");
            orderMapper.updateById(order);

            Product product = productMapper.selectById(order.getShangPH());
            if (product != null && "3".equals(product.getShangPT())) {
                product.setShangPT("1");
                productMapper.updateById(product);
            }
            return true;
        }
        return false;
    }

    public boolean payOrder(String dingDH, String xueH) {
        Order order = orderMapper.selectById(dingDH);
        if (order != null && order.getGouMXH().equals(xueH) && "0".equals(order.getDingDT())) {
            order.setDingDT("1");
            order.setFuKSJ(new Date()); // 付款时间
            orderMapper.updateById(order);
            return true;
        }
        return false;
    }

    public boolean shipOrder(String dingDH, String xueH) {
        Order order = orderMapper.selectById(dingDH);
        if (order != null && order.getXiaoSXH().equals(xueH) && "1".equals(order.getDingDT())) {
            order.setDingDT("2");
            order.setJiaoFSJ(new Date()); // 交付/发货时间
            orderMapper.updateById(order);
            return true;
        }
        return false;
    }

    public boolean confirmReceive(String dingDH, String xueH) {
        Order order = orderMapper.selectById(dingDH);
        if (order != null && order.getGouMXH().equals(xueH) && "2".equals(order.getDingDT())) {
            order.setDingDT("3");
            order.setShouHSJ(new Date()); // 收货时间
            orderMapper.updateById(order);
            return true;
        }
        return false;
    }
}