package com.example.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.secondhand.entity.Comment;
import com.example.secondhand.entity.FenLB;
import com.example.secondhand.entity.Product;
import com.example.secondhand.entity.User;
import com.example.secondhand.mapper.CommentMapper;
import com.example.secondhand.mapper.FenLBMapper;
import com.example.secondhand.mapper.ProductMapper;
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
public class ProductController {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private FenLBMapper fenLBMapper;

    @Autowired
    private CommentMapper commentMapper;

    // 1. 显示发布页面
    @GetMapping("/publish")
    public String publishPage(HttpSession session, Model model) {
        if (session.getAttribute("loginUser") == null) return "redirect:/";
        List<FenLB> categories = fenLBMapper.selectList(null);
        model.addAttribute("categories", categories);
        return "publish";
    }

    // 2. 处理发布请求
    @PostMapping("/doPublish")
    public String doPublish(Product product, HttpSession session, Model model) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) return "redirect:/";

        try {
            product.setFaBXH(loginUser.getXueH());
            product.setShangPT("1"); // 在售
            product.setFaBSJ(new Date());
            product.setLiuLCS(0);
            
            if (product.getJiaoFFS() == null || product.getJiaoFFS().isEmpty()) product.setJiaoFFS("3");
            if (product.getFengMT() == null || product.getFengMT().trim().isEmpty()) {
                product.setFengMT("https://via.placeholder.com/300x200?text=No+Image");
            }
            if (product.getYuanJ() == null) {
                product.setYuanJ(product.getShouJ() != null ? product.getShouJ() : new BigDecimal("0.00"));
            }

            // 防超长截断
            if (product.getFengMT().length() > 255) product.setFengMT(product.getFengMT().substring(0, 255));
            if (product.getShangPMC().length() > 50) product.setShangPMC(product.getShangPMC().substring(0, 50));
            if (product.getShangPMS() != null && product.getShangPMS().length() > 500) product.setShangPMS(product.getShangPMS().substring(0, 500));

            productMapper.insert(product);
            return "redirect:/index"; 
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "发布失败：" + e.getMessage());
            model.addAttribute("categories", fenLBMapper.selectList(null));
            return "publish"; 
        }
    }

    // 3. 显示首页（新增：回传 fenLH 保证下拉框选中状态）
    @GetMapping("/index")
    public String index(HttpSession session, Model model,
                        @RequestParam(value = "keyword", required = false) String keyword,
                        @RequestParam(value = "fenLH", required = false) Long fenLH,
                        @RequestParam(value = "sort", required = false) String sort) {
        if (session.getAttribute("loginUser") == null) return "redirect:/";
        
        QueryWrapper<Product> query = new QueryWrapper<>();
        query.eq("ShangPT", "1"); 
        
        if (keyword != null && !keyword.trim().isEmpty()) query.like("ShangPMC", keyword);
        if (fenLH != null) query.eq("FenLH", fenLH);
        
        // 排序逻辑
        if ("priceAsc".equals(sort)) {
            query.orderByAsc("ShouJ");
        } else if ("priceDesc".equals(sort)) {
            query.orderByDesc("ShouJ");
        } else {
            query.orderByDesc("FaBSJ");
        }
        
        List<Product> products = productMapper.selectList(query);
        
        model.addAttribute("products", products);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("fenLH", fenLH); // 新增回传
        model.addAttribute("categories", fenLBMapper.selectList(null));
        
        return "index";
    }

    // 4. 商品详情页（新增：判空逻辑）
    @GetMapping("/product/detail")
    public String detail(@RequestParam("id") Long id, Model model) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            return "redirect:/index"; // 商品不存在直接重定向回首页
        }
        model.addAttribute("product", product);
        
        QueryWrapper<Comment> query = new QueryWrapper<>();
        query.eq("ShangPH", id).orderByDesc("LiuYSJ");
        model.addAttribute("comments", commentMapper.selectList(query));
        
        return "detail";
    }

    // 5. 提交留言
    @PostMapping("/addComment")
    public String addComment(@RequestParam("shangPH") Long shangPH, 
                             @RequestParam("liuYNR") String liuYNR, 
                             HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";
        
        Comment comment = new Comment();
        comment.setShangPH(shangPH);
        comment.setLiuYXH(user.getXueH());
        comment.setLiuYNR(liuYNR);
        comment.setLiuYSJ(new Date());
        commentMapper.insert(comment);
        
        return "redirect:/product/detail?id=" + shangPH;
    }

    // 6. 显示编辑页面
    @GetMapping("/editProduct")
    public String editProductPage(@RequestParam("id") Long id, HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";
        
        Product product = productMapper.selectById(id);
        if (product == null || !product.getFaBXH().equals(user.getXueH())) {
            return "redirect:/myProducts"; 
        }
        
        model.addAttribute("product", product);
        model.addAttribute("categories", fenLBMapper.selectList(null));
        return "editProduct";
    }

    // 7. 处理编辑提交
    @PostMapping("/doEditProduct")
    public String doEditProduct(Product productForm, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";
        
        Product oldProduct = productMapper.selectById(productForm.getShangPH());
        if (oldProduct != null && oldProduct.getFaBXH().equals(user.getXueH())) {
            productForm.setFaBXH(oldProduct.getFaBXH());
            productForm.setShangPT(oldProduct.getShangPT());
            productForm.setFaBSJ(oldProduct.getFaBSJ());
            productForm.setLiuLCS(oldProduct.getLiuLCS());
            
            if (productForm.getFengMT() == null || productForm.getFengMT().trim().isEmpty()) {
                productForm.setFengMT(oldProduct.getFengMT());
            } else if (productForm.getFengMT().length() > 255) {
                productForm.setFengMT(productForm.getFengMT().substring(0, 255));
            }
            
            if (productForm.getShangPMC().length() > 50) productForm.setShangPMC(productForm.getShangPMC().substring(0, 50));
            if (productForm.getShangPMS() != null && productForm.getShangPMS().length() > 500) productForm.setShangPMS(productForm.getShangPMS().substring(0, 500));

            productMapper.updateById(productForm);
        }
        return "redirect:/myProducts";
    }
}