package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

@TableName("ShangPB")
public class Product {
    @TableId(value = "ShangPH", type = IdType.AUTO)
    private Long shangPH;
    @TableField("FaBXH") private String faBXH;
    @TableField("FenLH") private Long fenLH;
    @TableField("ShangPMC") private String shangPMC;
    @TableField("ShangPMS") private String shangPMS;
    @TableField("ShouJ") private BigDecimal shouJ;
    @TableField("YuanJ") private BigDecimal yuanJ;
    @TableField("JiaoYFS") private String jiaoYFS;
    @TableField("ChengS") private String chengS;
    @TableField("JiaoFFS") private String jiaoFFS;
    @TableField("FengMT") private String fengMT;
    @TableField("LiuLCS") private Integer liuLCS;
    @TableField("ShangPT") private String shangPT;
    @TableField("ShenHYJ") private String shenHYJ;
    @TableField("FaBSJ") private Date faBSJ;

    // 拍卖专用字段（加了 @DateTimeFormat 防止前端 datetime-local 提交报 400）
    @TableField("JiaJFD") private BigDecimal jiaJFD;
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @TableField("PaiMJZSJ") private Date paiMJZSJ;

    // 以物易物期望
    @TableField("QiWHW") private String qiWHW;

    public Long getShangPH() { return shangPH; } public void setShangPH(Long shangPH) { this.shangPH = shangPH; }
    public String getFaBXH() { return faBXH; } public void setFaBXH(String faBXH) { this.faBXH = faBXH; }
    public Long getFenLH() { return fenLH; } public void setFenLH(Long fenLH) { this.fenLH = fenLH; }
    public String getShangPMC() { return shangPMC; } public void setShangPMC(String shangPMC) { this.shangPMC = shangPMC; }
    public String getShangPMS() { return shangPMS; } public void setShangPMS(String shangPMS) { this.shangPMS = shangPMS; }
    public BigDecimal getShouJ() { return shouJ; } public void setShouJ(BigDecimal shouJ) { this.shouJ = shouJ; }
    public BigDecimal getYuanJ() { return yuanJ; } public void setYuanJ(BigDecimal yuanJ) { this.yuanJ = yuanJ; }
    public String getJiaoYFS() { return jiaoYFS; } public void setJiaoYFS(String jiaoYFS) { this.jiaoYFS = jiaoYFS; }
    public String getChengS() { return chengS; } public void setChengS(String chengS) { this.chengS = chengS; }
    public String getJiaoFFS() { return jiaoFFS; } public void setJiaoFFS(String jiaoFFS) { this.jiaoFFS = jiaoFFS; }
    public String getFengMT() { return fengMT; } public void setFengMT(String fengMT) { this.fengMT = fengMT; }
    public Integer getLiuLCS() { return liuLCS; } public void setLiuLCS(Integer liuLCS) { this.liuLCS = liuLCS; }
    public String getShangPT() { return shangPT; } public void setShangPT(String shangPT) { this.shangPT = shangPT; }
    public String getShenHYJ() { return shenHYJ; } public void setShenHYJ(String shenHYJ) { this.shenHYJ = shenHYJ; }
    public Date getFaBSJ() { return faBSJ; } public void setFaBSJ(Date faBSJ) { this.faBSJ = faBSJ; }
    public BigDecimal getJiaJFD() { return jiaJFD; } public void setJiaJFD(BigDecimal jiaJFD) { this.jiaJFD = jiaJFD; }
    public Date getPaiMJZSJ() { return paiMJZSJ; } public void setPaiMJZSJ(Date paiMJZSJ) { this.paiMJZSJ = paiMJZSJ; }
    public String getQiWHW() { return qiWHW; } public void setQiWHW(String qiWHW) { this.qiWHW = qiWHW; }
}