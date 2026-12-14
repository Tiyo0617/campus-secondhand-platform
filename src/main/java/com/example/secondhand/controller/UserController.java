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

    @Autowired private UserMapper userMapper;

    @GetMapping({"/", "/login"})
    public String loginPage() { return "login"; }

    @PostMapping("/doLogin")
    public String doLogin(String xueH, String miM, HttpSession session, Model model) {
        QueryWrapper<User> query = new QueryWrapper<>();
        query.eq("XueH", xueH).eq("MiM", miM);
        User user = userMapper.selectOne(query);
        if (user != null) {
            session.setAttribute("loginUser", user);
            return "redirect:/index";
        } else {
            model.addAttribute("error", "学号或密码错误");
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage() { return "register"; }

    @PostMapping("/doRegister")
    public String doRegister(User user, Model model) {
        if (userMapper.selectById(user.getXueH()) != null) {
            model.addAttribute("error", "该学号已注册！");
            return "register";
        }
        // 手机号唯一性校验（非空才查）
        if (user.getShouJH() != null && !user.getShouJH().trim().isEmpty()) {
            QueryWrapper<User> q = new QueryWrapper<>();
            q.eq("ShouJH", user.getShouJH().trim());
            if (userMapper.selectCount(q) > 0) {
                model.addAttribute("error", "该手机号已被注册！");
                return "register";
            }
        }
        if (user.getXueH() == null || user.getXueH().length() > 15 || user.getXingM() == null || user.getXingM().length() > 20) {
            model.addAttribute("error", "学号或姓名格式不合法");
            return "register";
        }

        user.setXinYF(100);
        user.setJueS("0");
        user.setZhangT("0");
        user.setZhuCSJ(new Date());
        userMapper.insert(user);
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}