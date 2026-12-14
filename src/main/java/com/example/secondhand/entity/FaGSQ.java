package com.example.secondhand.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("FaGSQB")
public class FaGSQ {
    @TableId(value = "ShenQH", type = IdType.AUTO) private Long shenQH;
    @TableField("ShenQXH") private String shenQXH;
    @TableField("ShenQT") private String shenQT;
    
    public Long getShenQH() { return shenQH; } public void setShenQH(Long shenQH) { this.shenQH = shenQH; }
    public String getShenQXH() { return shenQXH; } public void setShenQXH(String shenQXH) { this.shenQXH = shenQXH; }
    public String getShenQT() { return shenQT; } public void setShenQT(String shenQT) { this.shenQT = shenQT; }
}