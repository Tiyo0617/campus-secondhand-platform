package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@TableName("FaGSQB")
public class FaGSQ {
    @TableId(value = "ShenQH", type = IdType.AUTO)
    private Long shenQH;
    @TableField("ShenQXH") private String shenQXH;
    @TableField("ShenQLY") private String shenQLY;
    @TableField("ZhengMCL") private String zhengMCL;
    @TableField("ShenQT") private String shenQT;
    @TableField("ShenHXH") private String shenHXH;
    @TableField("ShenHYJ") private String shenHYJ;
    @TableField("ShenHSJ") private Date shenHSJ;
    @TableField("ShenQSJ") private Date shenQSJ;
    @TableField("BeiZ") private String beiZ;

    // 非数据库字段，页面显示用
    @TableField(exist = false) private String xingM;

    public Long getShenQH() { return shenQH; } public void setShenQH(Long shenQH) { this.shenQH = shenQH; }
    public String getShenQXH() { return shenQXH; } public void setShenQXH(String shenQXH) { this.shenQXH = shenQXH; }
    public String getShenQLY() { return shenQLY; } public void setShenQLY(String shenQLY) { this.shenQLY = shenQLY; }
    public String getZhengMCL() { return zhengMCL; } public void setZhengMCL(String zhengMCL) { this.zhengMCL = zhengMCL; }
    public String getShenQT() { return shenQT; } public void setShenQT(String shenQT) { this.shenQT = shenQT; }
    public String getShenHXH() { return shenHXH; } public void setShenHXH(String shenHXH) { this.shenHXH = shenHXH; }
    public String getShenHYJ() { return shenHYJ; } public void setShenHYJ(String shenHYJ) { this.shenHYJ = shenHYJ; }
    public Date getShenHSJ() { return shenHSJ; } public void setShenHSJ(Date shenHSJ) { this.shenHSJ = shenHSJ; }
    public Date getShenQSJ() { return shenQSJ; } public void setShenQSJ(Date shenQSJ) { this.shenQSJ = shenQSJ; }
    public String getBeiZ() { return beiZ; } public void setBeiZ(String beiZ) { this.beiZ = beiZ; }
    public String getXingM() { return xingM; } public void setXingM(String xingM) { this.xingM = xingM; }
}