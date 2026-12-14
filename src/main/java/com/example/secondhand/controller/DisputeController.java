package com.example.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.secondhand.entity.*;
import com.example.secondhand.mapper.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Controller
public class DisputeController {

    @Autowired private JiuFMapper jiuFMapper;
    @Autowired private TouPMapper touPMapper;
    @Autowired private FaGSQMapper faGSQMapper;
    @Autowired private OrderMapper orderMapper;
    @Autowired private UserMapper userMapper;

    private boolean isJudge(String xueH) {
        QueryWrapper<FaGSQ> query = new QueryWrapper<>();
        query.eq("ShenQXH", xueH).eq("ShenQT", "1");
        return faGSQMapper.selectCount(query) > 0;
    }

    @GetMapping("/dispute/apply")
    public String applyPage(@RequestParam("dingDH") String dingDH, HttpSession session, Model model) {
        if (session.getAttribute("loginUser") == null) return "redirect:/";
        model.addAttribute("dingDH", dingDH);
        return "dispute_apply";
    }

    @PostMapping("/doDispute")
    public String doDispute(JiuF jiuF, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";

        Order order = orderMapper.selectById(jiuF.getDingDH());
        if (order == null) return "redirect:/myOrders";
        // 只能由该订单的买家发起纠纷
        if (!order.getGouMXH().equals(user.getXueH())) return "redirect:/myOrders";

        // 同一订单只能立案一次
        QueryWrapper<JiuF> existQ = new QueryWrapper<>();
        existQ.eq("DingDH", jiuF.getDingDH());
        if (jiuFMapper.selectCount(existQ) > 0) return "redirect:/myOrders";

        if (jiuF.getJiuFSM() != null && jiuF.getJiuFSM().length() > 500) {
            jiuF.setJiuFSM(jiuF.getJiuFSM().substring(0, 500));
        }

        jiuF.setShenQXH(user.getXueH());
        jiuF.setBeiSQXH(order.getXiaoSXH());
        jiuF.setJiuFT("0");
        jiuF.setYingTPS(3);
        jiuF.setYiTPS(0);
        jiuF.setChuangJSJ(new Date());
        jiuFMapper.insert(jiuF);

        return "redirect:/dispute/list";
    }

    @GetMapping("/dispute/list")
    public String list(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";

        QueryWrapper<JiuF> query = new QueryWrapper<>();
        query.in("JiuFT", "0", "1").orderByAsc("ChuangJSJ");
        model.addAttribute("disputes", jiuFMapper.selectList(query));
        model.addAttribute("isJudge", isJudge(user.getXueH()));
        return "dispute_list";
    }

    @PostMapping("/dispute/accept")
    public String accept(@RequestParam("jiuFH") Long jiuFH, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null || !isJudge(user.getXueH())) return "redirect:/dispute/list";

        JiuF jiuF = jiuFMapper.selectById(jiuFH);
        if (jiuF != null && "0".equals(jiuF.getJiuFT())) {
            jiuF.setJiuFT("1");
            jiuF.setShouLXH(user.getXueH());
            jiuF.setShouLSJ(new Date());
            jiuFMapper.updateById(jiuF);
        }
        return "redirect:/dispute/detail?jiuFH=" + jiuFH;
    }

    @GetMapping("/dispute/detail")
    public String detail(@RequestParam("jiuFH") Long jiuFH, HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";

        JiuF jiuF = jiuFMapper.selectById(jiuFH);
        if (jiuF == null) return "redirect:/dispute/list";
        model.addAttribute("dispute", jiuF);
        model.addAttribute("isJudge", isJudge(user.getXueH()));

        QueryWrapper<TouP> query = new QueryWrapper<>();
        query.eq("JiuFH", jiuFH);
        model.addAttribute("votes", touPMapper.selectList(query));
        return "dispute_detail";
    }

    @PostMapping("/doVote")
    public String doVote(TouP touP, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null || !isJudge(user.getXueH())) return "redirect:/dispute/list";

        JiuF jiuF = jiuFMapper.selectById(touP.getJiuFH());
        if (jiuF == null || !"1".equals(jiuF.getJiuFT())) return "redirect:/dispute/list";

        QueryWrapper<TouP> checkQuery = new QueryWrapper<>();
        checkQuery.eq("JiuFH", touP.getJiuFH()).eq("FaGXH", user.getXueH());
        if (touPMapper.selectCount(checkQuery) > 0) {
            return "redirect:/dispute/detail?jiuFH=" + touP.getJiuFH();
        }

        touP.setFaGXH(user.getXueH());
        touP.setTouPSJ(new Date());
        touPMapper.insert(touP);

        jiuF.setYiTPS(jiuF.getYiTPS() + 1);

        if (jiuF.getYiTPS() >= jiuF.getYingTPS()) {
            QueryWrapper<TouP> allVotesQuery = new QueryWrapper<>();
            allVotesQuery.eq("JiuFH", jiuF.getJiuFH());
            List<TouP> allVotes = touPMapper.selectList(allVotesQuery);

            int supportApply = 0, supportDefend = 0;
            for (TouP v : allVotes) {
                if ("1".equals(v.getTouPJL())) supportApply++;
                if ("2".equals(v.getTouPJL())) supportDefend++;
            }

            jiuF.setJiuFT("2");
            jiuF.setJieASJ(new Date());
            if (supportApply >= 2) {
                jiuF.setCaiJJG("1");
                jiuF.setCaiJSM("多数票支持申请方，同意退款/赔付。");
                jiuF.setPeiFJE(new BigDecimal("99.00"));
                Order order = orderMapper.selectById(jiuF.getDingDH());
                if (order != null) { order.setDingDT("3"); orderMapper.updateById(order); }
            } else if (supportDefend >= 2) {
                jiuF.setCaiJJG("2");
                jiuF.setCaiJSM("多数票支持被申请方，驳回诉求。");
                jiuF.setPeiFJE(new BigDecimal("0.00"));
                Order order = orderMapper.selectById(jiuF.getDingDH());
                if (order != null) { order.setDingDT("3"); orderMapper.updateById(order); }
            } else {
                jiuF.setCaiJJG("3");
                jiuF.setCaiJSM("平票或证据不足，部分支持。");
            }
        }

        jiuFMapper.updateById(jiuF);
        return "redirect:/dispute/detail?jiuFH=" + touP.getJiuFH();
    }

    @GetMapping("/court")
    public String court(HttpSession session) {
        if (session.getAttribute("loginUser") == null) return "redirect:/";
        return "redirect:/dispute/list";
    }
}