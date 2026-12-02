package com.example.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("FenLB") // 对应数据库里的表名
public class FenLB {

    @TableId(type = IdType.AUTO)
    private Long fenLH;         // 分类号

    private Long shangJFenLH;   // 上级分类号

    private String fenLMC;      // 分类名称

    private String fenLTB;      // 分类图标

    private Integer paiXH;      // 排序号

    private String fenLT;       // 分类状态

    private java.util.Date chuangJSJ; // 创建时间

    private String beiZ;        // 备注

    // --- 下面是 Getter 和 Setter 方法 ---
    // (如果你用了 Lombok 插件，类名上面加个 @Data 注解就不需要写下面这些了，但为了防报错，我直接给你全写出来)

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

    public java.util.Date getChuangJSJ() { return chuangJSJ; }
    public void setChuangJSJ(java.util.Date chuangJSJ) { this.chuangJSJ = chuangJSJ; }

    public String getBeiZ() { return beiZ; }
    public void setBeiZ(String beiZ) { this.beiZ = beiZ; }
}