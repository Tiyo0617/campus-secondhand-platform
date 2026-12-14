package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.util.Date;

@TableName("DingDB")
public class Order {
    @TableId(value = "DingDH", type = IdType.INPUT)
    private String dingDH;

    @TableField("ShangPH") private Long shangPH;
    @TableField("GouMXH") private String gouMXH;
    @TableField("XiaoSXH") private String xiaoSXH;
    @TableField("JiaoYFS") private String jiaoYFS;
    @TableField("ChengJJ") private BigDecimal chengJJ;
    @TableField("HuanRSH") private Long huanRSH;
    @TableField("DingDT") private String dingDT;
    @TableField("FuKSJ") private Date fuKSJ;
    @TableField("JiaoFSJ") private Date jiaoFSJ;
    @TableField("ShouHSJ") private Date shouHSJ;
    @TableField("ChuangJSJ") private Date chuangJSJ;

    public String getDingDH() { return dingDH; } public void setDingDH(String dingDH) { this.dingDH = dingDH; }
    public Long getShangPH() { return shangPH; } public void setShangPH(Long shangPH) { this.shangPH = shangPH; }
    public String getGouMXH() { return gouMXH; } public void setGouMXH(String gouMXH) { this.gouMXH = gouMXH; }
    public String getXiaoSXH() { return xiaoSXH; } public void setXiaoSXH(String xiaoSXH) { this.xiaoSXH = xiaoSXH; }
    public String getJiaoYFS() { return jiaoYFS; } public void setJiaoYFS(String jiaoYFS) { this.jiaoYFS = jiaoYFS; }
    public BigDecimal getChengJJ() { return chengJJ; } public void setChengJJ(BigDecimal chengJJ) { this.chengJJ = chengJJ; }
    public Long getHuanRSH() { return huanRSH; } public void setHuanRSH(Long huanRSH) { this.huanRSH = huanRSH; }
    public String getDingDT() { return dingDT; } public void setDingDT(String dingDT) { this.dingDT = dingDT; }
    public Date getFuKSJ() { return fuKSJ; } public void setFuKSJ(Date fuKSJ) { this.fuKSJ = fuKSJ; }
    public Date getJiaoFSJ() { return jiaoFSJ; } public void setJiaoFSJ(Date jiaoFSJ) { this.jiaoFSJ = jiaoFSJ; }
    public Date getShouHSJ() { return shouHSJ; } public void setShouHSJ(Date shouHSJ) { this.shouHSJ = shouHSJ; }
    public Date getChuangJSJ() { return chuangJSJ; } public void setChuangJSJ(Date chuangJSJ) { this.chuangJSJ = chuangJSJ; }
}