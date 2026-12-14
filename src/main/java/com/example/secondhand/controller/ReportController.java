package com.example.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.secondhand.entity.JuB;
import com.example.secondhand.entity.User;
import com.example.secondhand.mapper.JuBMapper;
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
public class ReportController {
    @Autowired private JuBMapper juBMapper;

    // 修改了这里：加上了 required = false 和 defaultValue，防止直接点导航栏报错
    @GetMapping("/report")
    public String reportPage(
            @RequestParam(value = "beiJBLX", required = false, defaultValue = "1") String beiJBLX, 
            @RequestParam(value = "beiJBH", required = false, defaultValue = "0") String beiJBH, 
            HttpSession session, Model model) {
        if (session.getAttribute("loginUser") == null) return "redirect:/";
        model.addAttribute("beiJBLX", beiJBLX);
        model.addAttribute("beiJBH", beiJBH);
        return "report";
    }

    @PostMapping("/doReport")
    public String doReport(JuB juB, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";
        juB.setJuBXH(user.getXueH());
        juB.setChuLT("0");
        juB.setJuBSJ(new Date());
        juBMapper.insert(juB);
        return "redirect:/myReports";
    }

    @GetMapping("/myReports")
    public String myReports(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";
        QueryWrapper<JuB> query = new QueryWrapper<>();
        query.eq("JuBXH", user.getXueH()).orderByDesc("JuBSJ");
        List<JuB> reports = juBMapper.selectList(query);
        model.addAttribute("reports", reports);
        return "myReports";
    }
}