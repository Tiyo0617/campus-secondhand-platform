package com.example.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.secondhand.entity.FaGSQ;
import com.example.secondhand.entity.JuB;
import com.example.secondhand.entity.Product;
import com.example.secondhand.entity.User;
import com.example.secondhand.mapper.*;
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
public class AdminController {
    @Autowired private UserMapper userMapper;
    @Autowired private ProductMapper productMapper;
    @Autowired private OrderMapper orderMapper;
    @Autowired private JuBMapper juBMapper;
    @Autowired private FaGSQMapper faGSQMapper;

    private boolean isAdmin(HttpSession session) {
        User u = (User) session.getAttribute("loginUser");
        return u != null && "2".equals(u.getJueS());
    }

    @GetMapping("/admin")
    public String adminIndex(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/index";
        model.addAttribute("userCount", userMapper.selectCount(null));
        model.addAttribute("productCount", productMapper.selectCount(null));
        model.addAttribute("orderCount", orderMapper.selectCount(null));
        return "admin";
    }

    @GetMapping("/admin/users")
    public String adminUsers(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/index";
        model.addAttribute("users", userMapper.selectList(null));
        return "admin_users";
    }

    @GetMapping("/admin/products")
    public String adminProducts(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/index";
        model.addAttribute("products", productMapper.selectList(null));
        return "admin_products";
    }

    @GetMapping("/admin/reports")
    public String adminReports(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/index";
        QueryWrapper<JuB> query = new QueryWrapper<>();
        query.orderByAsc("ChuLT").orderByDesc("JuBSJ");
        model.addAttribute("reports", juBMapper.selectList(query));
        return "admin_reports";
    }

    @PostMapping("/admin/handleReport")
    public String handleReport(@RequestParam("juBH") Long juBH, @RequestParam("chuLT") String chuLT,
                               @RequestParam("chuLJG") String chuLJG, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/index";
        User admin = (User) session.getAttribute("loginUser");
        JuB report = juBMapper.selectById(juBH);
        if (report != null) {
            report.setChuLT(chuLT);
            report.setChuLJG(chuLJG);
            report.setChuLXH(admin.getXueH());
            report.setChuLSJ(new Date());
            juBMapper.updateById(report);
        }
        return "redirect:/admin/reports";
    }

    @PostMapping("/admin/offShelfProduct")
    public String offShelfProduct(@RequestParam("shangPH") Long shangPH, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/index";
        Product product = productMapper.selectById(shangPH);
        if (product != null) {
            product.setShangPT("4");
            product.setShenHYJ("管理员违规下架");
            productMapper.updateById(product);
        }
        return "redirect:/admin/products";
    }

    // 小法官申请列表
    @GetMapping("/admin/judges")
    public String adminJudges(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/index";
        QueryWrapper<FaGSQ> q = new QueryWrapper<>();
        q.orderByAsc("ShenQT").orderByDesc("ShenQSJ");
        List<FaGSQ> list = faGSQMapper.selectList(q);
        for (FaGSQ f : list) {
            User u = userMapper.selectById(f.getShenQXH());
            f.setXingM(u != null ? u.getXingM() : f.getShenQXH());
        }
        model.addAttribute("judges", list);
        return "admin_judges";
    }

    // 审核小法官申请
    @PostMapping("/admin/handleJudge")
    public String handleJudge(@RequestParam("shenQH") Long shenQH,
                              @RequestParam("shenQT") String shenQT,
                              @RequestParam(value = "shenHYJ", required = false) String shenHYJ,
                              HttpSession session) {
        if (!isAdmin(session)) return "redirect:/index";
        User admin = (User) session.getAttribute("loginUser");

        FaGSQ f = faGSQMapper.selectById(shenQH);
        if (f != null && "0".equals(f.getShenQT())) {
            f.setShenQT(shenQT);
            f.setShenHXH(admin.getXueH());
            f.setShenHSJ(new Date());
            f.setShenHYJ(shenHYJ == null ? "" : shenHYJ);
            faGSQMapper.updateById(f);

            // 审核通过时，同步把普通用户角色升级为小法官（1）
            if ("1".equals(shenQT)) {
                User applicant = userMapper.selectById(f.getShenQXH());
                if (applicant != null && "0".equals(applicant.getJueS())) {
                    applicant.setJueS("1");
                    userMapper.updateById(applicant);
                }
            }
        }
        return "redirect:/admin/judges";
    }
}