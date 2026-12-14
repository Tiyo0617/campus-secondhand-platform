package com.example.secondhand.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.util.Date;

@TableName("JingJB")
public class JingJ {
    @TableId(value = "JingJH", type = IdType.AUTO) private Long jingJH;
    @TableField("ShangPH") private Long shangPH;
    @TableField("ChuJXH") private String chuJXH;
    @TableField("ChuJJE") private BigDecimal chuJJE;
    @TableField("ChuJSJ") private Date chuJSJ;
    @TableField("ShiFZB") private String shiFZB;
    @TableField("JingJT") private String jingJT;

    public Long getJingJH() { return jingJH; } public void setJingJH(Long jingJH) { this.jingJH = jingJH; }
    public Long getShangPH() { return shangPH; } public void setShangPH(Long shangPH) { this.shangPH = shangPH; }
    public String getChuJXH() { return chuJXH; } public void setChuJXH(String chuJXH) { this.chuJXH = chuJXH; }
    public BigDecimal getChuJJE() { return chuJJE; } public void setChuJJE(BigDecimal chuJJE) { this.chuJJE = chuJJE; }
    public Date getChuJSJ() { return chuJSJ; } public void setChuJSJ(Date chuJSJ) { this.chuJSJ = chuJSJ; }
    public String getShiFZB() { return shiFZB; } public void setShiFZB(String shiFZB) { this.shiFZB = shiFZB; }
    public String getJingJT() { return jingJT; } public void setJingJT(String jingJT) { this.jingJT = jingJT; }
}