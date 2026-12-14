package com.example.secondhand.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ModelAndView handleException(Exception e) {
        e.printStackTrace();
        ModelAndView mv = new ModelAndView("error");
        mv.addObject("errorMsg", "系统开小差了：" + e.getMessage());
        return mv;
    }
}