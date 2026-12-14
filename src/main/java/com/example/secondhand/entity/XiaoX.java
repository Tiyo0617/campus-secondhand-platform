package com.example.secondhand.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@TableName("XiaoXB")
public class XiaoX {
    @TableId(value = "XiaoXH", type = IdType.AUTO)
    private Long xiaoXH;
    @TableField("HuiSH") private Long huiSH;
    @TableField("FaSXH") private String faSXH;
    @TableField("JieSXH") private String jieSXH;
    @TableField("XiaoXLX") private String xiaoXLX;
    @TableField("XiaoXNR") private String xiaoXNR;
    @TableField("ShiFYD") private String shiFYD;
    @TableField("DuQSJ") private Date duQSJ;
    @TableField("FaSSJ") private Date faSSJ;

    public Long getXiaoXH() { return xiaoXH; } public void setXiaoXH(Long xiaoXH) { this.xiaoXH = xiaoXH; }
    public Long getHuiSH() { return huiSH; } public void setHuiSH(Long huiSH) { this.huiSH = huiSH; }
    public String getFaSXH() { return faSXH; } public void setFaSXH(String faSXH) { this.faSXH = faSXH; }
    public String getJieSXH() { return jieSXH; } public void setJieSXH(String jieSXH) { this.jieSXH = jieSXH; }
    public String getXiaoXLX() { return xiaoXLX; } public void setXiaoXLX(String xiaoXLX) { this.xiaoXLX = xiaoXLX; }
    public String getXiaoXNR() { return xiaoXNR; } public void setXiaoXNR(String xiaoXNR) { this.xiaoXNR = xiaoXNR; }
    public String getShiFYD() { return shiFYD; } public void setShiFYD(String shiFYD) { this.shiFYD = shiFYD; }
    public Date getDuQSJ() { return duQSJ; } public void setDuQSJ(Date duQSJ) { this.duQSJ = duQSJ; }
    public Date getFaSSJ() { return faSSJ; } public void setFaSSJ(Date faSSJ) { this.faSSJ = faSSJ; }
}