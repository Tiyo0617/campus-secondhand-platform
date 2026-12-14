package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@TableName("JuBB")
public class JuB {
    @TableId(value = "JuBH", type = IdType.AUTO)
    private Long juBH;
    @TableField("JuBXH") private String juBXH;
    @TableField("BeiJBLX") private String beiJBLX;
    @TableField("BeiJBH") private String beiJBH;
    @TableField("JuBLX") private String juBLX;
    @TableField("JuBSM") private String juBSM;
    @TableField("ZhengJDZ") private String zhengJDZ;
    @TableField("ChuLT") private String chuLT;
    @TableField("ChuLXH") private String chuLXH;
    @TableField("ChuLJG") private String chuLJG;
    @TableField("ChuLSJ") private Date chuLSJ;
    @TableField("JuBSJ") private Date juBSJ;

    public Long getJuBH() { return juBH; } public void setJuBH(Long juBH) { this.juBH = juBH; }
    public String getJuBXH() { return juBXH; } public void setJuBXH(String juBXH) { this.juBXH = juBXH; }
    public String getBeiJBLX() { return beiJBLX; } public void setBeiJBLX(String beiJBLX) { this.beiJBLX = beiJBLX; }
    public String getBeiJBH() { return beiJBH; } public void setBeiJBH(String beiJBH) { this.beiJBH = beiJBH; }
    public String getJuBLX() { return juBLX; } public void setJuBLX(String juBLX) { this.juBLX = juBLX; }
    public String getJuBSM() { return juBSM; } public void setJuBSM(String juBSM) { this.juBSM = juBSM; }
    public String getZhengJDZ() { return zhengJDZ; } public void setZhengJDZ(String zhengJDZ) { this.zhengJDZ = zhengJDZ; }
    public String getChuLT() { return chuLT; } public void setChuLT(String chuLT) { this.chuLT = chuLT; }
    public String getChuLXH() { return chuLXH; } public void setChuLXH(String chuLXH) { this.chuLXH = chuLXH; }
    public String getChuLJG() { return chuLJG; } public void setChuLJG(String chuLJG) { this.chuLJG = chuLJG; }
    public Date getChuLSJ() { return chuLSJ; } public void setChuLSJ(Date chuLSJ) { this.chuLSJ = chuLSJ; }
    public Date getJuBSJ() { return juBSJ; } public void setJuBSJ(Date juBSJ) { this.juBSJ = juBSJ; }
}