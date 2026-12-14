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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Controller
public class ProductController {

    @Autowired private ProductMapper productMapper;
    @Autowired private FenLBMapper fenLBMapper;
    @Autowired private CommentMapper commentMapper;
    @Autowired private JingJMapper jingJMapper;
    @Autowired private OrderMapper orderMapper;

    @GetMapping("/publish")
    public String publishPage(HttpSession session, Model model) {
        if (session.getAttribute("loginUser") == null) return "redirect:/";
        model.addAttribute("categories", fenLBMapper.selectList(null));
        return "publish";
    }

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
            if (product.getYuanJ() == null) product.setYuanJ(product.getShouJ() != null ? product.getShouJ() : new BigDecimal("0.00"));

            productMapper.insert(product);
            return "redirect:/index"; 
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "发布失败：" + e.getMessage());
            model.addAttribute("categories", fenLBMapper.selectList(null));
            return "publish"; 
        }
    }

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
        
        if ("priceAsc".equals(sort)) query.orderByAsc("ShouJ");
        else if ("priceDesc".equals(sort)) query.orderByDesc("ShouJ");
        else query.orderByDesc("FaBSJ");
        
        model.addAttribute("products", productMapper.selectList(query));
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("fenLH", fenLH); 
        model.addAttribute("categories", fenLBMapper.selectList(null));
        return "index";
    }

    @GetMapping("/product/detail")
    public String detail(@RequestParam("id") Long id, HttpSession session, Model model) {
        // 核心逻辑：每次打开详情页，检查是否到期需要结算
        settleIfExpired(id);

        Product product = productMapper.selectById(id);
        if (product == null) return "redirect:/index";
        
        model.addAttribute("product", product);
        
        QueryWrapper<Comment> query = new QueryWrapper<>();
        query.eq("ShangPH", id).orderByDesc("LiuYSJ");
        model.addAttribute("comments", commentMapper.selectList(query));

        User user = (User) session.getAttribute("loginUser");

        // 如果是拍卖，查出价记录
        if ("3".equals(product.getJiaoYFS())) {
            QueryWrapper<JingJ> bidQuery = new QueryWrapper<>();
            bidQuery.eq("ShangPH", id).orderByDesc("ChuJJE");
            List<JingJ> bids = jingJMapper.selectList(bidQuery);
            model.addAttribute("bids", bids);
        }

        // 如果是以物易物，查在售商品
        if ("2".equals(product.getJiaoYFS()) && user != null && !product.getFaBXH().equals(user.getXueH())) {
            QueryWrapper<Product> myQuery = new QueryWrapper<>();
            myQuery.eq("FaBXH", user.getXueH()).eq("ShangPT", "1");
            model.addAttribute("myProducts", productMapper.selectList(myQuery));
        }
        
        return "detail";
    }

    // 出价接口
    @PostMapping("/doBid")
    public String doBid(@RequestParam("shangPH") Long shangPH, @RequestParam("chuJJE") BigDecimal chuJJE, 
                        HttpSession session, RedirectAttributes attributes) {
        User me = (User) session.getAttribute("loginUser");
        if (me == null) return "redirect:/";
        
        settleIfExpired(shangPH);
        Product p = productMapper.selectById(shangPH);
        
        if (p != null && "1".equals(p.getShangPT()) && !p.getFaBXH().equals(me.getXueH())) {
            // 校验时间
            if (p.getPaiMJZSJ() != null && new Date().after(p.getPaiMJZSJ())) {
                attributes.addFlashAttribute("errorMsg", "拍卖已截止！");
                return "redirect:/product/detail?id=" + shangPH;
            }

            // 校验金额
            QueryWrapper<JingJ> query = new QueryWrapper<>();
            query.eq("ShangPH", shangPH).orderByDesc("ChuJJE").last("LIMIT 1");
            JingJ highestBid = jingJMapper.selectOne(query);
            BigDecimal minPrice = highestBid != null ? highestBid.getChuJJE().add(p.getJiaJFD()) : p.getShouJ();

            if (chuJJE.compareTo(minPrice) < 0) {
                attributes.addFlashAttribute("errorMsg", "出价必须大于等于 ¥" + minPrice);
                return "redirect:/product/detail?id=" + shangPH;
            }

            JingJ bid = new JingJ();
            bid.setShangPH(shangPH);
            bid.setChuJXH(me.getXueH());
            bid.setChuJJE(chuJJE);
            bid.setChuJSJ(new Date());
            bid.setShiFZB("0");
            bid.setJingJT("0");
            jingJMapper.insert(bid);
        }
        return "redirect:/product/detail?id=" + shangPH;
    }

    // 惰性结算逻辑
    private void settleIfExpired(Long shangPH) {
        Product p = productMapper.selectById(shangPH);
        if (p != null && "3".equals(p.getJiaoYFS()) && "1".equals(p.getShangPT()) && p.getPaiMJZSJ() != null) {
            if (new Date().after(p.getPaiMJZSJ())) {
                // 已到期，找最高出价
                QueryWrapper<JingJ> query = new QueryWrapper<>();
                query.eq("ShangPH", shangPH).orderByDesc("ChuJJE").last("LIMIT 1");
                JingJ highest = jingJMapper.selectOne(query);

                if (highest != null) {
                    // 更新中标状态
                    highest.setShiFZB("1");
                    jingJMapper.updateById(highest);

                    // 生成订单
                    Order order = new Order();
                    order.setDingDH("DD" + System.currentTimeMillis() + (int)(Math.random()*900+100));
                    order.setShangPH(shangPH);
                    order.setGouMXH(highest.getChuJXH());
                    order.setXiaoSXH(p.getFaBXH());
                    order.setJiaoYFS("3");
                    order.setChengJJ(highest.getChuJJE());
                    order.setDingDT("0"); // 待付款
                    order.setChuangJSJ(new Date());
                    orderMapper.insert(order);
                }
                
                // 无论有没有人出价，商品都下架
                p.setShangPT(highest != null ? "3" : "2"); 
                productMapper.updateById(p);
            }
        }
    }

    @PostMapping("/addComment")
    public String addComment(@RequestParam("shangPH") Long shangPH, @RequestParam("liuYNR") String liuYNR, HttpSession session) {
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

    @GetMapping("/editProduct")
    public String editProductPage(@RequestParam("id") Long id, HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/";
        Product product = productMapper.selectById(id);
        if (product == null || !product.getFaBXH().equals(user.getXueH())) return "redirect:/myProducts"; 
        model.addAttribute("product", product);
        model.addAttribute("categories", fenLBMapper.selectList(null));
        return "editProduct";
    }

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
            }
            productMapper.updateById(productForm);
        }
        return "redirect:/myProducts";
    }
}