package com.example.secondhand.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@TableName("HuiHB")
public class HuiH {
    @TableId(value = "HuiSH", type = IdType.AUTO)
    private Long huiSH;
    @TableField("YongAXH") private String yongAXH;
    @TableField("YongBXH") private String yongBXH;
    @TableField("ShangPH") private Long shangPH;
    @TableField("ZuiHNR") private String zuiHNR;
    @TableField("ZuiHSJ") private Date zuiHSJ;
    @TableField("AWeiDS") private Integer aWeiDS;
    @TableField("BWeiDS") private Integer bWeiDS;
    @TableField("ChuangJSJ") private Date chuangJSJ;
    
    // 非数据库字段，方便页面显示对方名字
    @TableField(exist = false) private String otherName;
    @TableField(exist = false) private Integer myUnread;

    public Long getHuiSH() { return huiSH; } public void setHuiSH(Long huiSH) { this.huiSH = huiSH; }
    public String getYongAXH() { return yongAXH; } public void setYongAXH(String yongAXH) { this.yongAXH = yongAXH; }
    public String getYongBXH() { return yongBXH; } public void setYongBXH(String yongBXH) { this.yongBXH = yongBXH; }
    public Long getShangPH() { return shangPH; } public void setShangPH(Long shangPH) { this.shangPH = shangPH; }
    public String getZuiHNR() { return zuiHNR; } public void setZuiHNR(String zuiHNR) { this.zuiHNR = zuiHNR; }
    public Date getZuiHSJ() { return zuiHSJ; } public void setZuiHSJ(Date zuiHSJ) { this.zuiHSJ = zuiHSJ; }
    public Integer getAWeiDS() { return aWeiDS; } public void setAWeiDS(Integer aWeiDS) { this.aWeiDS = aWeiDS; }
    public Integer getBWeiDS() { return bWeiDS; } public void setBWeiDS(Integer bWeiDS) { this.bWeiDS = bWeiDS; }
    public Date getChuangJSJ() { return chuangJSJ; } public void setChuangJSJ(Date chuangJSJ) { this.chuangJSJ = chuangJSJ; }
    public String getOtherName() { return otherName; } public void setOtherName(String otherName) { this.otherName = otherName; }
    public Integer getMyUnread() { return myUnread; } public void setMyUnread(Integer myUnread) { this.myUnread = myUnread; }
}