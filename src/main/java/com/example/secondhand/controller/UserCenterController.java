package com.example.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.secondhand.entity.FaGSQ;
import com.example.secondhand.entity.Order;
import com.example.secondhand.entity.Product;
import com.example.secondhand.entity.User;
import com.example.secondhand.mapper.FaGSQMapper;
import com.example.secondhand.mapper.OrderMapper;
import com.example.secondhand.mapper.ProductMapper;
import com.example.secondhand.mapper.UserMapper;
import com.example.secondhand.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;
import java.util.List;

@Controller
public class UserCenterController {

    @Autowired private ProductMapper productMapper;
    @Autowired private OrderMapper orderMapper;
    @Autowired private UserMapper userMapper;
    @Autowired private OrderService orderService;
    @Autowired private FaGSQMapper faGSQMapper;

    @GetMapping("/myProducts")
    public String myProducts(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";
        QueryWrapper<Product> query = new QueryWrapper<>();
        query.eq("FaBXH", user.getXueH()).orderByDesc("FaBSJ");
        model.addAttribute("products", productMapper.selectList(query));
        return "myProducts";
    }

    @PostMapping("/offShelf")
    public String offShelf(@RequestParam("shangPH") Long shangPH, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";
        Product product = productMapper.selectById(shangPH);
        if (product != null && product.getFaBXH().equals(user.getXueH()) && "1".equals(product.getShangPT())) {
            product.setShangPT("2");
            productMapper.updateById(product);
        }
        return "redirect:/myProducts";
    }

    @GetMapping("/mySales")
    public String mySales(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";
        QueryWrapper<Order> query = new QueryWrapper<>();
        query.eq("XiaoSXH", user.getXueH()).orderByDesc("ChuangJSJ");
        model.addAttribute("orders", orderMapper.selectList(query));
        return "mySales";
    }

    @PostMapping("/shipOrder")
    public String shipOrder(@RequestParam("dingDH") String dingDH, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user != null) orderService.shipOrder(dingDH, user.getXueH());
        return "redirect:/mySales";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        User current = (User) session.getAttribute("loginUser");
        if (current == null) return "redirect:/";
        // 查当前用户最近一条小法官申请
        QueryWrapper<FaGSQ> q = new QueryWrapper<>();
        q.eq("ShenQXH", current.getXueH()).orderByDesc("ShenQSJ").last("LIMIT 1");
        model.addAttribute("judgeApply", faGSQMapper.selectOne(q));
        return "profile";
    }

    // 提交小法官申请
    @PostMapping("/applyJudge")
    public String applyJudge(@RequestParam("shenQLY") String shenQLY, HttpSession session) {
        User current = (User) session.getAttribute("loginUser");
        if (current == null) return "redirect:/";
        if (shenQLY == null || shenQLY.trim().isEmpty()) return "redirect:/profile?error=judgeEmpty";
        if (shenQLY.length() > 300) shenQLY = shenQLY.substring(0, 300);

        // 已有待审核或已通过的申请，不允许重复提交
        QueryWrapper<FaGSQ> existQ = new QueryWrapper<>();
        existQ.eq("ShenQXH", current.getXueH()).in("ShenQT", "0", "1");
        if (faGSQMapper.selectCount(existQ) > 0) {
            return "redirect:/profile?error=judgeExist";
        }

        FaGSQ apply = new FaGSQ();
        apply.setShenQXH(current.getXueH());
        apply.setShenQLY(shenQLY.trim());
        apply.setShenQT("0");
        apply.setShenQSJ(new Date());
        faGSQMapper.insert(apply);
        return "redirect:/profile?success=judge";
    }

    @PostMapping("/updateProfile")
    public String updateProfile(User userForm, HttpSession session) {
        User currentUser = (User) session.getAttribute("loginUser");
        if (currentUser == null) return "redirect:/";

        if (userForm.getShouJH() != null && !userForm.getShouJH().trim().isEmpty()) {
            QueryWrapper<User> q = new QueryWrapper<>();
            q.eq("ShouJH", userForm.getShouJH().trim()).ne("XueH", currentUser.getXueH());
            if (userMapper.selectCount(q) > 0) {
                return "redirect:/profile?error=phone";
            }
        }

        currentUser.setNiC(userForm.getNiC());
        currentUser.setShouJH(userForm.getShouJH());
        currentUser.setYouX(userForm.getYouX());
        currentUser.setXueY(userForm.getXueY());
        currentUser.setZhuanYBJ(userForm.getZhuanYBJ());
        userMapper.updateById(currentUser);
        session.setAttribute("loginUser", currentUser);
        return "redirect:/profile?success=true";
    }
}