package com.example.secondhand;

import com.example.secondhand.entity.FenLB;
import com.example.secondhand.mapper.FenLBMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class LoginController {

    @Autowired
    private FenLBMapper fenLBMapper;

    @GetMapping("/")
    public String loginPage() {
        return "login";
    }

    // 临时验证接口
    @GetMapping("/testDb")
    @ResponseBody
    public String testDb() {
        // 调用我们手写的查询方法
        FenLB firstData = fenLBMapper.getFirstOne();
        if (firstData != null) {
            return "连接成功！查出的第一条数据是：" + firstData.getFenLMC();
        }
        return "连接成功，但表中无数据。";
    }
}