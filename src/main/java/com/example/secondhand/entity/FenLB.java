package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@TableName("FenLB")
public class FenLB {
    @TableId(value = "FenLH", type = IdType.AUTO)
    private Long fenLH;

    @TableField("ShangJFenLH")
    private Long shangJFenLH;

    @TableField("FenLMC")
    private String fenLMC;

    @TableField("FenLTB")
    private String fenLTB;

    @TableField("PaiXH")
    private Integer paiXH;

    @TableField("FenLT")
    private String fenLT;

    @TableField("ChuangJSJ")
    private Date chuangJSJ;

    @TableField("BeiZ")
    private String beiZ;

    // 生成 Getter 和 Setter
    public Long getFenLH() { return fenLH; }
    public void setFenLH(Long fenLH) { this.fenLH = fenLH; }
    public Long getShangJFenLH() { return shangJFenLH; }
    public void setShangJFenLH(Long shangJFenLH) { this.shangJFenLH = shangJFenLH; }
    public String getFenLMC() { return fenLMC; }
    public void setFenLMC(String fenLMC) { this.fenLMC = fenLMC; }
    public String getFenLTB() { return fenLTB; }
    public void setFenLTB(String fenLTB) { this.fenLTB = fenLTB; }
    public Integer getPaiXH() { return paiXH; }
    public void setPaiXH(Integer paiXH) { this.paiXH = paiXH; }
    public String getFenLT() { return fenLT; }
    public void setFenLT(String fenLT) { this.fenLT = fenLT; }
    public Date getChuangJSJ() { return chuangJSJ; }
    public void setChuangJSJ(Date chuangJSJ) { this.chuangJSJ = chuangJSJ; }
    public String getBeiZ() { return beiZ; }
    public void setBeiZ(String beiZ) { this.beiZ = beiZ; }
}