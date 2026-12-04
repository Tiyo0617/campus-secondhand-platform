package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@TableName("YongHB")
public class User {
    @TableId(value = "XueH", type = IdType.INPUT)
    private String xueH;

    @TableField("XingM")
    private String xingM;

    @TableField("MiM")
    private String miM;

    @TableField("NiC")
    private String niC;

    @TableField("XingB")
    private String xingB;

    @TableField("ShouJH")
    private String shouJH;

    @TableField("YouX")
    private String youX;

    @TableField("TouXT")
    private String touXT;

    @TableField("XueY")
    private String xueY;

    @TableField("ZhuanYBJ")
    private String zhuanYBJ;

    @TableField("XinYF")
    private Integer xinYF;

    @TableField("JueS")
    private String jueS;

    @TableField("ZhangT")
    private String zhangT;

    @TableField("ZhuCSJ")
    private Date zhuCSJ;

    @TableField("ZuiHDLSJ")
    private Date zuiHDLSJ;

    @TableField("BeiZ")
    private String beiZ;

    // ========== 下面是所有的 Getter 和 Setter ==========

    public String getXueH() { return xueH; }
    public void setXueH(String xueH) { this.xueH = xueH; }

    public String getXingM() { return xingM; }
    public void setXingM(String xingM) { this.xingM = xingM; }

    public String getMiM() { return miM; }
    public void setMiM(String miM) { this.miM = miM; }

    public String getNiC() { return niC; }
    public void setNiC(String niC) { this.niC = niC; }

    public String getXingB() { return xingB; }
    public void setXingB(String xingB) { this.xingB = xingB; }

    public String getShouJH() { return shouJH; }
    public void setShouJH(String shouJH) { this.shouJH = shouJH; }

    public String getYouX() { return youX; }
    public void setYouX(String youX) { this.youX = youX; }

    public String getTouXT() { return touXT; }
    public void setTouXT(String touXT) { this.touXT = touXT; }

    public String getXueY() { return xueY; }
    public void setXueY(String xueY) { this.xueY = xueY; }

    public String getZhuanYBJ() { return zhuanYBJ; }
    public void setZhuanYBJ(String zhuanYBJ) { this.zhuanYBJ = zhuanYBJ; }

    public Integer getXinYF() { return xinYF; }
    public void setXinYF(Integer xinYF) { this.xinYF = xinYF; }

    public String getJueS() { return jueS; }
    public void setJueS(String jueS) { this.jueS = jueS; }

    public String getZhangT() { return zhangT; }
    public void setZhangT(String zhangT) { this.zhangT = zhangT; }

    public Date getZhuCSJ() { return zhuCSJ; }
    public void setZhuCSJ(Date zhuCSJ) { this.zhuCSJ = zhuCSJ; }

    public Date getZuiHDLSJ() { return zuiHDLSJ; }
    public void setZuiHDLSJ(Date zuiHDLSJ) { this.zuiHDLSJ = zuiHDLSJ; }

    public String getBeiZ() { return beiZ; }
    public void setBeiZ(String beiZ) { this.beiZ = beiZ; }
}