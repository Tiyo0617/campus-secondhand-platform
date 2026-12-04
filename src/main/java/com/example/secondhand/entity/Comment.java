package com.example.secondhand.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@TableName("LiuYB")
public class Comment {
    @TableId(value = "LiuYH", type = IdType.AUTO)
    private Long liuYH;
    @TableField("ShangPH")
    private Long shangPH;
    @TableField("LiuYXH")
    private String liuYXH;
    @TableField("LiuYNR")
    private String liuYNR;
    @TableField("LiuYSJ")
    private Date liuYSJ;

    public Long getLiuYH() { return liuYH; }
    public void setLiuYH(Long liuYH) { this.liuYH = liuYH; }
    public Long getShangPH() { return shangPH; }
    public void setShangPH(Long shangPH) { this.shangPH = shangPH; }
    public String getLiuYXH() { return liuYXH; }
    public void setLiuYXH(String liuYXH) { this.liuYXH = liuYXH; }
    public String getLiuYNR() { return liuYNR; }
    public void setLiuYNR(String liuYNR) { this.liuYNR = liuYNR; }
    public Date getLiuYSJ() { return liuYSJ; }
    public void setLiuYSJ(Date liuYSJ) { this.liuYSJ = liuYSJ; }
}