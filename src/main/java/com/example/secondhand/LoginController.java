package com.example.secondhand;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/") 
    public String loginPage() {
        // 返回 templates 文件夹下的 login.html
        return "login"; 
    }
}