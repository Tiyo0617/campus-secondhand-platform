package com.example.secondhand.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@TableName("JiuFB")
public class JiuF {
    @TableId(value = "JiuFH", type = IdType.AUTO) private Long jiuFH;
    @TableField("DingDH") private String dingDH;
    @TableField("ShenQXH") private String shenQXH;
    @TableField("BeiSQXH") private String beiSQXH;
    @TableField("JiuFLX") private String jiuFLX;
    @TableField("JiuFSM") private String jiuFSM;
    @TableField("ZhengJDZ") private String zhengJDZ;
    @TableField("ShouLXH") private String shouLXH;
    @TableField("JiuFT") private String jiuFT;
    @TableField("CaiJJG") private String caiJJG;
    @TableField("PeiFJE") private java.math.BigDecimal peiFJE;
    @TableField("CaiJSM") private String caiJSM;
    @TableField("ShouLSJ") private Date shouLSJ;
    @TableField("JieASJ") private Date jieASJ;
    @TableField("ChuangJSJ") private Date chuangJSJ;
    @TableField("HeYXH") private String heYXH;
    @TableField("YingTPS") private Integer yingTPS;
    @TableField("YiTPS") private Integer yiTPS;

    // 生成 Getter 和 Setter
    public Long getJiuFH() { return jiuFH; } public void setJiuFH(Long jiuFH) { this.jiuFH = jiuFH; }
    public String getDingDH() { return dingDH; } public void setDingDH(String dingDH) { this.dingDH = dingDH; }
    public String getShenQXH() { return shenQXH; } public void setShenQXH(String shenQXH) { this.shenQXH = shenQXH; }
    public String getBeiSQXH() { return beiSQXH; } public void setBeiSQXH(String beiSQXH) { this.beiSQXH = beiSQXH; }
    public String getJiuFLX() { return jiuFLX; } public void setJiuFLX(String jiuFLX) { this.jiuFLX = jiuFLX; }
    public String getJiuFSM() { return jiuFSM; } public void setJiuFSM(String jiuFSM) { this.jiuFSM = jiuFSM; }
    public String getZhengJDZ() { return zhengJDZ; } public void setZhengJDZ(String zhengJDZ) { this.zhengJDZ = zhengJDZ; }
    public String getShouLXH() { return shouLXH; } public void setShouLXH(String shouLXH) { this.shouLXH = shouLXH; }
    public String getJiuFT() { return jiuFT; } public void setJiuFT(String jiuFT) { this.jiuFT = jiuFT; }
    public String getCaiJJG() { return caiJJG; } public void setCaiJJG(String caiJJG) { this.caiJJG = caiJJG; }
    public java.math.BigDecimal getPeiFJE() { return peiFJE; } public void setPeiFJE(java.math.BigDecimal peiFJE) { this.peiFJE = peiFJE; }
    public String getCaiJSM() { return caiJSM; } public void setCaiJSM(String caiJSM) { this.caiJSM = caiJSM; }
    public Date getShouLSJ() { return shouLSJ; } public void setShouLSJ(Date shouLSJ) { this.shouLSJ = shouLSJ; }
    public Date getJieASJ() { return jieASJ; } public void setJieASJ(Date jieASJ) { this.jieASJ = jieASJ; }
    public Date getChuangJSJ() { return chuangJSJ; } public void setChuangJSJ(Date chuangJSJ) { this.chuangJSJ = chuangJSJ; }
    public String getHeYXH() { return heYXH; } public void setHeYXH(String heYXH) { this.heYXH = heYXH; }
    public Integer getYingTPS() { return yingTPS; } public void setYingTPS(Integer yingTPS) { this.yingTPS = yingTPS; }
    public Integer getYiTPS() { return yiTPS; } public void setYiTPS(Integer yiTPS) { this.yiTPS = yiTPS; }
}