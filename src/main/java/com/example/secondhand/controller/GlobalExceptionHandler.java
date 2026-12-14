package com.example.secondhand.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ModelAndView handleException(Exception e) {
        e.printStackTrace(); // 控制台保留完整日志供排查
        ModelAndView mv = new ModelAndView("error");
        mv.addObject("errorMsg", "系统繁忙或输入数据不合法，请返回重试");
        return mv;
    }
}