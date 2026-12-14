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

import java.util.Date;
import java.util.List;

@Controller
public class DisputeController {

    @Autowired private JiuFMapper jiuFMapper;
    @Autowired private TouPMapper touPMapper;
    @Autowired private FaGSQMapper faGSQMapper;
    @Autowired private OrderMapper orderMapper;
    @Autowired private UserMapper userMapper;

    // 判断是否是小法官
    private boolean isJudge(String xueH) {
        QueryWrapper<FaGSQ> query = new QueryWrapper<>();
        query.eq("ShenQXH", xueH).eq("ShenQT", "1");
        return faGSQMapper.selectCount(query) > 0;
    }

    // 1. 申请纠纷页面
    @GetMapping("/dispute/apply")
    public String applyPage(@RequestParam("dingDH") String dingDH, Model model) {
        model.addAttribute("dingDH", dingDH);
        return "dispute_apply";
    }

    // 2. 提交纠纷
    @PostMapping("/doDispute")
    public String doDispute(JiuF jiuF, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";
        
        Order order = orderMapper.selectById(jiuF.getDingDH());
        if(order == null) return "redirect:/myOrders";

        jiuF.setShenQXH(user.getXueH());
        jiuF.setBeiSQXH(order.getXiaoSXH());
        jiuF.setJiuFT("0"); // 0待受理
        jiuF.setYingTPS(3); // 默认需要3票
        jiuF.setYiTPS(0);
        jiuF.setChuangJSJ(new Date());
        jiuFMapper.insert(jiuF);

        return "redirect:/dispute/list";
    }

    // 3. 小法庭列表
    @GetMapping("/dispute/list")
    public String list(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";

        // 查询待受理和审理中的案件
        QueryWrapper<JiuF> query = new QueryWrapper<>();
        query.in("JiuFT", "0", "1").orderByAsc("ChuangJSJ");
        model.addAttribute("disputes", jiuFMapper.selectList(query));
        model.addAttribute("isJudge", isJudge(user.getXueH()));
        return "dispute_list";
    }

    // 4. 小法官接单
    @PostMapping("/dispute/accept")
    public String accept(@RequestParam("jiuFH") Long jiuFH, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null || !isJudge(user.getXueH())) return "redirect:/dispute/list";

        JiuF jiuF = jiuFMapper.selectById(jiuFH);
        if (jiuF != null && "0".equals(jiuF.getJiuFT())) {
            jiuF.setJiuFT("1"); // 审理中
            jiuF.setShouLXH(user.getXueH());
            jiuF.setShouLSJ(new Date());
            jiuFMapper.updateById(jiuF);
        }
        return "redirect:/dispute/detail?jiuFH=" + jiuFH;
    }

    // 5. 案件详情与投票页
    @GetMapping("/dispute/detail")
    public String detail(@RequestParam("jiuFH") Long jiuFH, HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";

        JiuF jiuF = jiuFMapper.selectById(jiuFH);
        model.addAttribute("dispute", jiuF);
        model.addAttribute("isJudge", isJudge(user.getXueH()));

        QueryWrapper<TouP> query = new QueryWrapper<>();
        query.eq("JiuFH", jiuFH);
        model.addAttribute("votes", touPMapper.selectList(query));
        return "dispute_detail";
    }

    // 6. 小法官投票
    @PostMapping("/doVote")
    public String doVote(TouP touP, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null || !isJudge(user.getXueH())) return "redirect:/dispute/list";

        JiuF jiuF = jiuFMapper.selectById(touP.getJiuFH());
        if (jiuF == null || !"1".equals(jiuF.getJiuFT())) return "redirect:/dispute/list";

        // 防重复投票
        QueryWrapper<TouP> checkQuery = new QueryWrapper<>();
        checkQuery.eq("JiuFH", touP.getJiuFH()).eq("FaGXH", user.getXueH());
        if (touPMapper.selectCount(checkQuery) > 0) {
            return "redirect:/dispute/detail?jiuFH=" + touP.getJiuFH();
        }

        touP.setFaGXH(user.getXueH());
        touP.setTouPSJ(new Date());
        touPMapper.insert(touP);

        // 更新已投票数
        jiuF.setYiTPS(jiuF.getYiTPS() + 1);

        // 满 3 票计算裁决
        if (jiuF.getYiTPS() >= jiuF.getYingTPS()) {
            QueryWrapper<TouP> allVotesQuery = new QueryWrapper<>();
            allVotesQuery.eq("JiuFH", jiuF.getJiuFH());
            List<TouP> allVotes = touPMapper.selectList(allVotesQuery);
            
            int supportApply = 0; // 支持申请方
            int supportDefend = 0; // 支持被申请方
            for (TouP v : allVotes) {
                if ("1".equals(v.getTouPJL())) supportApply++;
                if ("2".equals(v.getTouPJL())) supportDefend++;
            }

            jiuF.setJiuFT("2"); // 已裁决
            jiuF.setJieASJ(new Date());
            if (supportApply >= 2) {
                jiuF.setCaiJJG("1"); // 支持申请方
                jiuF.setCaiJSM("多数票支持申请方，同意退款/赔付。");
                jiuF.setPeiFJE(new java.math.BigDecimal("99.00")); // 演示金额
                // 回写订单状态为已完成（或已退款）
            } else if (supportDefend >= 2) {
                jiuF.setCaiJJG("2"); // 支持被申请方
                jiuF.setCaiJSM("多数票支持被申请方，驳回诉求。");
                jiuF.setPeiFJE(new java.math.BigDecimal("0.00"));
            } else {
                jiuF.setCaiJJG("3"); // 部分支持或平票
                jiuF.setCaiJSM("平票或证据不足，部分支持。");
            }
        }

        jiuFMapper.updateById(jiuF);
        return "redirect:/dispute/detail?jiuFH=" + touP.getJiuFH();
    }

    // 解决冲突：接管原 PlaceholderController 的 /court
    @GetMapping("/court")
    public String court(HttpSession session) {
        return "redirect:/dispute/list";
    }
}