package com.example.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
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
public class MessageController {

    @Autowired private HuiHMapper huiHMapper;
    @Autowired private XiaoXMapper xiaoXMapper;
    @Autowired private UserMapper userMapper;

    // 判断当前用户是否属于该会话
    private boolean inSession(HuiH s, String xueH) {
        return s != null && (s.getYongAXH().equals(xueH) || s.getYongBXH().equals(xueH));
    }

    @GetMapping("/messages")
    public String messages(HttpSession session, Model model) {
        User me = (User) session.getAttribute("loginUser");
        if (me == null) return "redirect:/";

        QueryWrapper<HuiH> query = new QueryWrapper<>();
        query.and(w -> w.eq("YongAXH", me.getXueH()).or().eq("YongBXH", me.getXueH()));
        query.orderByDesc("ZuiHSJ");
        List<HuiH> list = huiHMapper.selectList(query);

        for (HuiH h : list) {
            String otherXH = h.getYongAXH().equals(me.getXueH()) ? h.getYongBXH() : h.getYongAXH();
            User other = userMapper.selectById(otherXH);
            h.setOtherName(other != null ? other.getXingM() : otherXH);
            h.setMyUnread(h.getYongAXH().equals(me.getXueH()) ? h.getAWeiDS() : h.getBWeiDS());
        }
        model.addAttribute("sessions", list);
        return "messages";
    }

    @PostMapping("/message/start")
    public String startMessage(@RequestParam("shangPH") Long shangPH, @RequestParam("toXH") String toXH, HttpSession session) {
        User me = (User) session.getAttribute("loginUser");
        if (me == null) return "redirect:/";
        if (toXH == null || toXH.equals(me.getXueH())) return "redirect:/index"; // 不能给自己发

        String a = me.getXueH().compareTo(toXH) < 0 ? me.getXueH() : toXH;
        String b = me.getXueH().compareTo(toXH) < 0 ? toXH : me.getXueH();

        QueryWrapper<HuiH> query = new QueryWrapper<>();
        query.eq("YongAXH", a).eq("YongBXH", b);
        HuiH exist = huiHMapper.selectOne(query);

        if (exist == null) {
            exist = new HuiH();
            exist.setYongAXH(a); exist.setYongBXH(b);
            exist.setShangPH(shangPH);
            exist.setAWeiDS(0); exist.setBWeiDS(0);
            exist.setChuangJSJ(new Date());
            exist.setZuiHSJ(new Date());
            exist.setZuiHNR("会话已建立");
            huiHMapper.insert(exist);
        }
        return "redirect:/message/chat?huiSH=" + exist.getHuiSH();
    }

    @GetMapping("/message/chat")
    public String chat(@RequestParam("huiSH") Long huiSH, HttpSession session, Model model) {
        User me = (User) session.getAttribute("loginUser");
        if (me == null) return "redirect:/";

        HuiH sessionObj = huiHMapper.selectById(huiSH);
        // 越权校验：只能看自己参与的会话
        if (!inSession(sessionObj, me.getXueH())) return "redirect:/messages";

        boolean isA = sessionObj.getYongAXH().equals(me.getXueH());
        UpdateWrapper<HuiH> up = new UpdateWrapper<>();
        up.eq("HuiSH", huiSH).set(isA ? "AWeiDS" : "BWeiDS", 0);
        huiHMapper.update(null, up);

        UpdateWrapper<XiaoX> upMsg = new UpdateWrapper<>();
        upMsg.eq("HuiSH", huiSH).eq("JieSXH", me.getXueH()).eq("ShiFYD", "0");
        upMsg.set("ShiFYD", "1").set("DuQSJ", new Date());
        xiaoXMapper.update(null, upMsg);

        QueryWrapper<XiaoX> query = new QueryWrapper<>();
        query.eq("HuiSH", huiSH).orderByAsc("FaSSJ");
        model.addAttribute("sessionObj", sessionObj);
        model.addAttribute("messages", xiaoXMapper.selectList(query));
        return "chat";
    }

    @PostMapping("/message/send")
    public String send(@RequestParam("huiSH") Long huiSH, @RequestParam("content") String content, HttpSession session) {
        User me = (User) session.getAttribute("loginUser");
        if (me == null || content == null || content.trim().isEmpty()) return "redirect:/messages";
        if (content.length() > 500) content = content.substring(0, 500);

        HuiH sessionObj = huiHMapper.selectById(huiSH);
        // 越权校验：只能在自己参与的会话里发言
        if (!inSession(sessionObj, me.getXueH())) return "redirect:/messages";

        boolean isA = sessionObj.getYongAXH().equals(me.getXueH());
        String toXH = isA ? sessionObj.getYongBXH() : sessionObj.getYongAXH();

        XiaoX msg = new XiaoX();
        msg.setHuiSH(huiSH); msg.setFaSXH(me.getXueH()); msg.setJieSXH(toXH);
        msg.setXiaoXLX("1"); msg.setXiaoXNR(content); msg.setShiFYD("0"); msg.setFaSSJ(new Date());
        xiaoXMapper.insert(msg);

        UpdateWrapper<HuiH> up = new UpdateWrapper<>();
        up.eq("HuiSH", huiSH).set("ZuiHNR", content).set("ZuiHSJ", new Date());
        if (isA) up.setSql("BWeiDS = BWeiDS + 1");
        else up.setSql("AWeiDS = AWeiDS + 1");
        huiHMapper.update(null, up);

        return "redirect:/message/chat?huiSH=" + huiSH;
    }
}