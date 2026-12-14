package com.example.secondhand.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@TableName("TouPB")
public class TouP {
    @TableId(value = "TouPH", type = IdType.AUTO) private Long touPH;
    @TableField("JiuFH") private Long jiuFH;
    @TableField("FaGXH") private String faGXH;
    @TableField("TouPJL") private String touPJL;
    @TableField("TouPLY") private String touPLY;
    @TableField("TouPSJ") private Date touPSJ;

    public Long getTouPH() { return touPH; } public void setTouPH(Long touPH) { this.touPH = touPH; }
    public Long getJiuFH() { return jiuFH; } public void setJiuFH(Long jiuFH) { this.jiuFH = jiuFH; }
    public String getFaGXH() { return faGXH; } public void setFaGXH(String faGXH) { this.faGXH = faGXH; }
    public String getTouPJL() { return touPJL; } public void setTouPJL(String touPJL) { this.touPJL = touPJL; }
    public String getTouPLY() { return touPLY; } public void setTouPLY(String touPLY) { this.touPLY = touPLY; }
    public Date getTouPSJ() { return touPSJ; } public void setTouPSJ(Date touPSJ) { this.touPSJ = touPSJ; }
}