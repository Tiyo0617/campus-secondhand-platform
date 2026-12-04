package com.example.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.secondhand.entity.User;
import com.example.secondhand.mapper.UserMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Date;

@Controller
public class UserController {

    @Autowired
    private UserMapper userMapper;

    // 1. 显示登录页
    @GetMapping({"/", "/login"})
    public String loginPage() {
        return "login";
    }

    // 2. 处理登录请求
    @PostMapping("/doLogin")
    public String doLogin(String xueH, String miM, HttpSession session, Model model) {
        QueryWrapper<User> query = new QueryWrapper<>();
        query.eq("XueH", xueH).eq("MiM", miM);
        User user = userMapper.selectOne(query);

        if (user != null) {
            // 登录成功，把用户信息存入 Session
            session.setAttribute("loginUser", user);
            return "redirect:/index"; // 去首页（后续做）
        } else {
            model.addAttribute("error", "学号或密码错误");
            return "login";
        }
    }

    // 3. 显示注册页
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // 4. 处理注册请求
    @PostMapping("/doRegister")
    public String doRegister(User user, Model model) {
        // 检查学号是否已存在
        if (userMapper.selectById(user.getXueH()) != null) {
            model.addAttribute("error", "该学号已注册！");
            return "register";
        }
        
        // 补全默认字段
        user.setXinYF(100); // 默认信用分100
        user.setJueS("0");  // 普通用户
        user.setZhangT("0"); // 正常状态
        user.setZhuCSJ(new Date()); // 注册时间
        
        userMapper.insert(user);
        return "redirect:/"; // 注册成功，跳转登录页
    }

    // 5. 注销
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // 清空 Session
        return "redirect:/";
    }
}