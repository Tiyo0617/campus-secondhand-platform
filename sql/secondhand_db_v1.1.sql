-- =============================================================
-- 校园二手物品交易平台 数据库建表脚本 v1.1
-- 编制：陈孜妤 / 万诗妍        日期：2026-11-30
-- 对应文档：《数据库设计说明书（v1.1）》
-- 命名规范：与文档“字段表示”完全一致（拼音缩写）
--           首字全拼 + 其余字首字母；“号/编号”以 H 结尾
-- 环境：MySQL 8.0 / InnoDB / utf8mb4
-- 说明：字段名自 v1.1 起冻结，此后变更须记入 CHANGELOG 并同步文档
-- CHANGELOG:
--   2026-11-25  v1.0 初版，13 张表（9 模块主表 + 4 辅助表）
--   2026-11-30  v1.1 按评审结论修订：
--               YongHB.XinYF/ZhangT 备注补扣分与禁言规则
--               DingDB.ChengJJ 允许空、去掉大于0约束（以物易物无现金）
--               DingDB.WeiYJE 允许空、去掉默认值，仅拍卖填写
--               DingDB.DingDT 新增状态 7 待互换（以物易物分支）
--               JiuFB 新增 HeYXH / YingTPS / YiTPS（三人合议与计票）
--               JiuFB.CaiJJG 裁决规则补“同向票 >=2”
-- =============================================================

CREATE DATABASE IF NOT EXISTS secondhand_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE secondhand_db;

-- -------------------------------------------------------------
-- 表 1  用户信息表 YongHB        （M1 用户模块）
-- -------------------------------------------------------------
CREATE TABLE YongHB (
    XueH      VARCHAR(15)      NOT NULL                COMMENT '学号，主码，也是登录用户名',
    XingM     VARCHAR(20)      NOT NULL                COMMENT '姓名，真实姓名',
    MiM       VARCHAR(60)      NOT NULL                COMMENT '密码，存 BCrypt 密文',
    NiC       VARCHAR(20)      DEFAULT NULL            COMMENT '昵称，站内展示名',
    XingB     CHAR(1)          DEFAULT NULL            COMMENT '性别 f女 m男',
    ShouJH    VARCHAR(11)      DEFAULT NULL            COMMENT '手机号，唯一',
    YouX      VARCHAR(50)      DEFAULT NULL            COMMENT '邮箱',
    TouXT     VARCHAR(100)     DEFAULT NULL            COMMENT '头像地址',
    XueY      VARCHAR(30)      DEFAULT NULL            COMMENT '学院',
    ZhuanYBJ  VARCHAR(30)      DEFAULT NULL            COMMENT '专业班级',
    XinYF     INT              NOT NULL DEFAULT 100    COMMENT '信用分 0~100，初始100；举报属实-10，纠纷败诉-20，拍卖违约-30；低于60转禁言',
    JueS      CHAR(1)          NOT NULL DEFAULT '0'    COMMENT '角色 0普通 1小法官 2管理员',
    ZhangT    CHAR(1)          NOT NULL DEFAULT '0'    COMMENT '账号状态 0正常 1禁言(信用分<60，管理员人工解除) 2封禁 3已注销',
    ZhuCSJ    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    ZuiHDLSJ  DATETIME         DEFAULT NULL            COMMENT '最后登录时间',
    BeiZ      VARCHAR(200)     DEFAULT NULL            COMMENT '备用字段',
    PRIMARY KEY (XueH),
    UNIQUE KEY uk_yonghb_shoujh (ShouJH),
    KEY idx_yonghb_jues_zhangt (JueS, ZhangT),
    CONSTRAINT ck_yonghb_xingb CHECK (XingB IN ('f', 'm')),
    CONSTRAINT ck_yonghb_xinyf CHECK (XinYF BETWEEN 0 AND 100)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '用户信息表（M1）';

-- -------------------------------------------------------------
-- 表 2  商品分类表 FenLB        （M2 分类模块）
-- -------------------------------------------------------------
CREATE TABLE FenLB (
    FenLH       BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '分类号，主码',
    ShangJFenLH BIGINT UNSIGNED DEFAULT NULL            COMMENT '上级分类号，空表示一级分类',
    FenLMC      VARCHAR(30)     NOT NULL                COMMENT '分类名称',
    FenLTB      VARCHAR(100)    DEFAULT NULL            COMMENT '分类图标',
    PaiXH       INT             NOT NULL DEFAULT 0      COMMENT '排序号，小者靠前',
    FenLT       CHAR(1)         NOT NULL DEFAULT '1'    COMMENT '分类状态 0停用 1启用',
    ChuangJSJ   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    BeiZ        VARCHAR(200)    DEFAULT NULL            COMMENT '备用字段',
    PRIMARY KEY (FenLH),
    UNIQUE KEY uk_fenlb_parent_name (ShangJFenLH, FenLMC),
    KEY idx_fenlb_t_paixh (FenLT, PaiXH),
    CONSTRAINT fk_fenlb_parent FOREIGN KEY (ShangJFenLH)
        REFERENCES FenLB (FenLH) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '商品分类表（M2）';

-- -------------------------------------------------------------
-- 表 3  商品信息表 ShangPB     （M3 商品模块）
-- -------------------------------------------------------------
CREATE TABLE ShangPB (
    ShangPH   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '商品号，主码',
    FaBXH     VARCHAR(15)     NOT NULL                COMMENT '发布学号，卖家',
    FenLH     BIGINT UNSIGNED NOT NULL                COMMENT '分类号',
    ShangPMC  VARCHAR(50)     NOT NULL                COMMENT '商品名称',
    ShangPMS  VARCHAR(500)    DEFAULT NULL            COMMENT '商品描述',
    ShouJ     DECIMAL(10,2)   NOT NULL                COMMENT '售价，拍卖时为起拍价',
    YuanJ     DECIMAL(10,2)   DEFAULT NULL            COMMENT '原价，仅展示',
    JiaoYFS   CHAR(1)         NOT NULL                COMMENT '交易方式 1出售 2以物易物 3拍卖',
    ChengS    VARCHAR(10)     NOT NULL                COMMENT '成色，全新或1~9成新',
    JiaoFFS   CHAR(1)         NOT NULL DEFAULT '3'    COMMENT '交付方式 1包邮 2同城自提 3面交',
    FengMT    VARCHAR(100)    DEFAULT NULL            COMMENT '封面图',
    QiWHW     VARCHAR(100)    DEFAULT NULL            COMMENT '期望换物，仅以物易物',
    JiaJFD    DECIMAL(10,2)   DEFAULT NULL            COMMENT '加价幅度，仅拍卖',
    PaiMJZSJ  DATETIME        DEFAULT NULL            COMMENT '拍卖截止时间，仅拍卖',
    LiuLCS    INT             NOT NULL DEFAULT 0      COMMENT '浏览次数',
    ShangPT   CHAR(1)         NOT NULL DEFAULT '0'    COMMENT '状态 0待审核 1在售 2已下架 3已成交 4违规下架',
    ShenHYJ   VARCHAR(100)    DEFAULT NULL            COMMENT '审核意见',
    FaBSJ     DATETIME        DEFAULT NULL            COMMENT '发布时间',
    BeiZ      VARCHAR(200)    DEFAULT NULL            COMMENT '备用字段',
    PRIMARY KEY (ShangPH),
    KEY idx_shangpb_fabxh (FaBXH),
    KEY idx_shangpb_list (ShangPT, FenLH, FaBSJ),
    KEY idx_shangpb_jiaoyfs (JiaoYFS, ShangPT),
    CONSTRAINT fk_shangpb_fabxh FOREIGN KEY (FaBXH)
        REFERENCES YongHB (XueH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_shangpb_fenlh FOREIGN KEY (FenLH)
        REFERENCES FenLB (FenLH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT ck_shangpb_shouj CHECK (ShouJ >= 0),
    CONSTRAINT ck_shangpb_jiaoyfs CHECK (JiaoYFS IN ('1', '2', '3')),
    CONSTRAINT ck_shangpb_shangpt CHECK (ShangPT IN ('0', '1', '2', '3', '4'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '商品信息表（M3）';

-- -------------------------------------------------------------
-- 表 4  商品图片表 ShangPTB    （M3 辅助）
-- -------------------------------------------------------------
CREATE TABLE ShangPTB (
    TuPH      BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '图片号，主码',
    ShangPH   BIGINT UNSIGNED NOT NULL                COMMENT '商品号',
    TuPDZ     VARCHAR(100)    NOT NULL                COMMENT '图片地址',
    PaiXH     INT             NOT NULL DEFAULT 0      COMMENT '排序号，小者为封面',
    BeiZ      VARCHAR(200)    DEFAULT NULL            COMMENT '备用字段',
    PRIMARY KEY (TuPH),
    KEY idx_shangptb_shangph (ShangPH, PaiXH),
    CONSTRAINT fk_shangptb_shangph FOREIGN KEY (ShangPH)
        REFERENCES ShangPB (ShangPH) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '商品图片表（M3 辅助）';

-- -------------------------------------------------------------
-- 表 5  订单信息表 DingDB      （M4 订单模块）
-- -------------------------------------------------------------
CREATE TABLE DingDB (
    DingDH    VARCHAR(20)     NOT NULL                COMMENT '订单号，主码，业务单号',
    ShangPH   BIGINT UNSIGNED NOT NULL                COMMENT '商品号',
    GouMXH    VARCHAR(15)     NOT NULL                COMMENT '购买学号，买家',
    XiaoSXH   VARCHAR(15)     NOT NULL                COMMENT '销售学号，卖家',
    JiaoYFS   CHAR(1)         NOT NULL                COMMENT '交易方式 1出售 2以物易物 3拍卖',
    ChengJJ   DECIMAL(10,2)   DEFAULT NULL            COMMENT '成交价；出售/拍卖必填>0，以物易物无现金可空或0',
    HuanRSH   BIGINT UNSIGNED DEFAULT NULL            COMMENT '换入商品号，仅以物易物',
    ZhiFFS    CHAR(1)         DEFAULT NULL            COMMENT '支付方式 1在线 2面交现金；以物易物留空',
    ShouHRXM  VARCHAR(20)     DEFAULT NULL            COMMENT '收货人姓名',
    ShouHDH   VARCHAR(11)     DEFAULT NULL            COMMENT '收货电话',
    ShouHDZ   VARCHAR(100)    DEFAULT NULL            COMMENT '收货地址',
    DingDT    CHAR(1)         NOT NULL DEFAULT '0'    COMMENT '状态 0待付款 1待发货 2待收货 3已完成 4已取消 5退款中 6已退款 7待互换(以物易物)',
    FuKSJ     DATETIME        DEFAULT NULL            COMMENT '付款时间',
    JiaoFSJ   DATETIME        DEFAULT NULL            COMMENT '交付时间',
    ShouHSJ   DATETIME        DEFAULT NULL            COMMENT '收货时间',
    QuXYJ     VARCHAR(100)    DEFAULT NULL            COMMENT '取消原因',
    WeiYJE    DECIMAL(10,2)   DEFAULT NULL            COMMENT '违约金额；仅拍卖填写(成交价10%，最低5元)，其他类型留空',
    MaiJBZ    VARCHAR(100)    DEFAULT NULL            COMMENT '买家备注',
    ChuangJSJ DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    BeiZ      VARCHAR(200)    DEFAULT NULL            COMMENT '备用字段',
    PRIMARY KEY (DingDH),
    KEY idx_dingdb_goum (GouMXH, DingDT),
    KEY idx_dingdb_xiaos (XiaoSXH, DingDT),
    KEY idx_dingdb_shangph (ShangPH),
    CONSTRAINT fk_dingdb_shangph FOREIGN KEY (ShangPH)
        REFERENCES ShangPB (ShangPH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_dingdb_goum FOREIGN KEY (GouMXH)
        REFERENCES YongHB (XueH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_dingdb_xiaos FOREIGN KEY (XiaoSXH)
        REFERENCES YongHB (XueH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_dingdb_huanrs FOREIGN KEY (HuanRSH)
        REFERENCES ShangPB (ShangPH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT ck_dingdb_chengjj CHECK (ChengJJ IS NULL OR ChengJJ >= 0),
    CONSTRAINT ck_dingdb_weiyje CHECK (WeiYJE IS NULL OR WeiYJE >= 0),
    CONSTRAINT ck_dingdb_dingdt CHECK (DingDT IN ('0','1','2','3','4','5','6','7'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '订单信息表（M4）';

-- -------------------------------------------------------------
-- 表 6  竞价记录表 JingJB      （M4 辅助）
-- -------------------------------------------------------------
CREATE TABLE JingJB (
    JingJH   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '竞价号，主码',
    ShangPH  BIGINT UNSIGNED NOT NULL                COMMENT '商品号',
    ChuJXH   VARCHAR(15)     NOT NULL                COMMENT '出价学号',
    ChuJJE   DECIMAL(10,2)   NOT NULL                COMMENT '出价金额',
    ChuJSJ   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '出价时间',
    ShiFZB   CHAR(1)         NOT NULL DEFAULT '0'    COMMENT '是否中标 0否 1是',
    JingJT   CHAR(1)         NOT NULL DEFAULT '0'    COMMENT '状态 0有效 1已撤销 2违约',
    BeiZ     VARCHAR(200)    DEFAULT NULL            COMMENT '备用字段',
    PRIMARY KEY (JingJH),
    KEY idx_jingjb_shangph_jj (ShangPH, ChuJJE),
    KEY idx_jingjb_chujxh (ChuJXH),
    CONSTRAINT fk_jingjb_shangph FOREIGN KEY (ShangPH)
        REFERENCES ShangPB (ShangPH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_jingjb_chujxh FOREIGN KEY (ChuJXH)
        REFERENCES YongHB (XueH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT ck_jingjb_chujje CHECK (ChuJJE >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '竞价记录表（M4 辅助）';

-- -------------------------------------------------------------
-- 表 7  商品留言表 LiuYB       （M5 留言模块）
-- -------------------------------------------------------------
CREATE TABLE LiuYB (
    LiuYH    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '留言号，主码',
    ShangPH  BIGINT UNSIGNED NOT NULL                COMMENT '商品号',
    LiuYXH   VARCHAR(15)     NOT NULL                COMMENT '留言学号',
    FuLYH    BIGINT UNSIGNED DEFAULT NULL            COMMENT '父留言号，空为顶层留言',
    LiuYNR   VARCHAR(500)    NOT NULL                COMMENT '留言内容',
    ShiFYD   CHAR(1)         NOT NULL DEFAULT '0'    COMMENT '是否已读 0未读 1已读',
    LiuYT    CHAR(1)         NOT NULL DEFAULT '0'    COMMENT '状态 0正常 1已隐藏',
    LiuYSJ   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '留言时间',
    BeiZ     VARCHAR(200)    DEFAULT NULL            COMMENT '备用字段',
    PRIMARY KEY (LiuYH),
    KEY idx_liuyb_shangph (ShangPH, LiuYSJ),
    KEY idx_liuyb_fulyh (FuLYH),
    CONSTRAINT fk_liuyb_shangph FOREIGN KEY (ShangPH)
        REFERENCES ShangPB (ShangPH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_liuyb_liuyxh FOREIGN KEY (LiuYXH)
        REFERENCES YongHB (XueH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_liuyb_fulyh FOREIGN KEY (FuLYH)
        REFERENCES LiuYB (LiuYH) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '商品留言表（M5）';

-- -------------------------------------------------------------
-- 表 8  私信会话表 HuiHB       （M6 辅助）
-- -------------------------------------------------------------
CREATE TABLE HuiHB (
    HuiSH     BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '会话号，主码',
    YongAXH   VARCHAR(15)     NOT NULL                COMMENT '用户A学号，取较小者',
    YongBXH   VARCHAR(15)     NOT NULL                COMMENT '用户B学号，取较大者',
    ShangPH   BIGINT UNSIGNED DEFAULT NULL            COMMENT '关联商品号，可空',
    ZuiHNR    VARCHAR(100)    DEFAULT NULL            COMMENT '最后内容预览',
    ZuiHSJ    DATETIME        DEFAULT NULL            COMMENT '最后消息时间',
    AWeiDS    INT             NOT NULL DEFAULT 0      COMMENT 'A未读数',
    BWeiDS    INT             NOT NULL DEFAULT 0      COMMENT 'B未读数',
    ChuangJSJ DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    BeiZ      VARCHAR(200)    DEFAULT NULL            COMMENT '备用字段',
    PRIMARY KEY (HuiSH),
    UNIQUE KEY uk_huihb_users (YongAXH, YongBXH),
    KEY idx_huihb_axh (YongAXH, ZuiHSJ),
    KEY idx_huihb_bxh (YongBXH, ZuiHSJ),
    CONSTRAINT fk_huihb_axh FOREIGN KEY (YongAXH)
        REFERENCES YongHB (XueH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_huihb_bxh FOREIGN KEY (YongBXH)
        REFERENCES YongHB (XueH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_huihb_shangph FOREIGN KEY (ShangPH)
        REFERENCES ShangPB (ShangPH) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT ck_huihb_order CHECK (YongAXH < YongBXH)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '私信会话表（M6 辅助）';

-- -------------------------------------------------------------
-- 表 9  消息表 XiaoXB          （M6 私信模块）
-- -------------------------------------------------------------
CREATE TABLE XiaoXB (
    XiaoXH   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '消息号，主码',
    HuiSH    BIGINT UNSIGNED NOT NULL                COMMENT '会话号',
    FaSXH    VARCHAR(15)     NOT NULL                COMMENT '发送学号',
    JieSXH   VARCHAR(15)     NOT NULL                COMMENT '接收学号',
    XiaoXLX  CHAR(1)         NOT NULL DEFAULT '1'    COMMENT '类型 1文本 2图片',
    XiaoXNR  VARCHAR(500)    NOT NULL                COMMENT '消息内容，文本或图片地址',
    ShiFYD   CHAR(1)         NOT NULL DEFAULT '0'    COMMENT '是否已读 0未读 1已读',
    DuQSJ    DATETIME        DEFAULT NULL            COMMENT '读取时间',
    FaSSJ    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    BeiZ     VARCHAR(200)    DEFAULT NULL            COMMENT '备用字段',
    PRIMARY KEY (XiaoXH),
    KEY idx_xiaoxb_huish (HuiSH, FaSSJ),
    KEY idx_xiaoxb_jiesxh (JieSXH, ShiFYD),
    CONSTRAINT fk_xiaoxb_huish FOREIGN KEY (HuiSH)
        REFERENCES HuiHB (HuiSH) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_xiaoxb_fasxh FOREIGN KEY (FaSXH)
        REFERENCES YongHB (XueH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_xiaoxb_jiesxh FOREIGN KEY (JieSXH)
        REFERENCES YongHB (XueH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT ck_xiaoxb_type CHECK (XiaoXLX IN ('1', '2'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '消息表（M6）';

-- -------------------------------------------------------------
-- 表 10 纠纷信息表 JiuFB       （M7 纠纷模块）
-- -------------------------------------------------------------
CREATE TABLE JiuFB (
    JiuFH     BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '纠纷号，主码',
    DingDH    VARCHAR(20)     NOT NULL                COMMENT '订单号，一单一案',
    ShenQXH   VARCHAR(15)     NOT NULL                COMMENT '申请学号',
    BeiSQXH   VARCHAR(15)     NOT NULL                COMMENT '被申请学号',
    JiuFLX    CHAR(1)         NOT NULL                COMMENT '类型 1描述不符 2未发货 3退款争议 4商品损坏 5其他',
    JiuFSM    VARCHAR(500)    NOT NULL                COMMENT '纠纷说明与诉求',
    ZhengJDZ  VARCHAR(200)    DEFAULT NULL            COMMENT '证据地址，多张逗号分隔',
    ShouLXH   VARCHAR(15)     DEFAULT NULL            COMMENT '主审学号，指向主审小法官；空表示待派单',
    HeYXH     VARCHAR(50)     DEFAULT NULL            COMMENT '合议学号，三名小法官学号逗号分隔，派单时写入',
    YingTPS   INT             NOT NULL DEFAULT 3      COMMENT '应投票数，三人合议',
    YiTPS     INT             NOT NULL DEFAULT 0      COMMENT '已投票数，每收一票加1；等于3表示三票已齐',
    JiuFT     CHAR(1)         NOT NULL DEFAULT '0'    COMMENT '状态 0待受理 1审理中 2已裁决 3已撤销 4超时关闭',
    CaiJJG    CHAR(1)         DEFAULT NULL            COMMENT '裁决 0未裁决 1支持申请方 2支持被申请方 3部分支持；同向票>=2即出裁决',
    PeiFJE    DECIMAL(10,2)   NOT NULL DEFAULT 0.00   COMMENT '赔付金额',
    CaiJSM    VARCHAR(200)    DEFAULT NULL            COMMENT '裁决说明，须写明票数',
    ShouLSJ   DATETIME        DEFAULT NULL            COMMENT '受理时间',
    JieASJ    DATETIME        DEFAULT NULL            COMMENT '结案时间',
    ChuangJSJ DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '立案时间',
    BeiZ      VARCHAR(200)    DEFAULT NULL            COMMENT '备用字段',
    PRIMARY KEY (JiuFH),
    UNIQUE KEY uk_jiufb_dingdh (DingDH),
    KEY idx_jiufb_shoulxh (ShouLXH, JiuFT),
    KEY idx_jiufb_jiuft (JiuFT, ChuangJSJ),
    CONSTRAINT fk_jiufb_dingdh FOREIGN KEY (DingDH)
        REFERENCES DingDB (DingDH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_jiufb_shenqxh FOREIGN KEY (ShenQXH)
        REFERENCES YongHB (XueH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_jiufb_beisqxh FOREIGN KEY (BeiSQXH)
        REFERENCES YongHB (XueH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_jiufb_shoulxh FOREIGN KEY (ShouLXH)
        REFERENCES YongHB (XueH) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT ck_jiufb_jiuflx CHECK (JiuFLX IN ('1', '2', '3', '4', '5')),
    CONSTRAINT ck_jiufb_peifje CHECK (PeiFJE >= 0),
    CONSTRAINT ck_jiufb_yitps CHECK (YiTPS >= 0 AND YiTPS <= YingTPS)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '纠纷信息表（M7）';

-- -------------------------------------------------------------
-- 表 11 小法官申请表 FaGSQB   （M7 辅助）
-- -------------------------------------------------------------
CREATE TABLE FaGSQB (
    ShenQH   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '申请号，主码',
    ShenQXH  VARCHAR(15)     NOT NULL                COMMENT '申请学号',
    ShenQLY  VARCHAR(300)    NOT NULL                COMMENT '申请理由',
    ZhengMCL VARCHAR(200)    DEFAULT NULL            COMMENT '证明材料，多张逗号分隔',
    ShenQT   CHAR(1)         NOT NULL DEFAULT '0'    COMMENT '状态 0待审核 1通过 2驳回',
    ShenHXH  VARCHAR(15)     DEFAULT NULL            COMMENT '审核学号，管理员',
    ShenHYJ  VARCHAR(100)    DEFAULT NULL            COMMENT '审核意见',
    ShenHSJ  DATETIME        DEFAULT NULL            COMMENT '审核时间',
    ShenQSJ  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    BeiZ     VARCHAR(200)    DEFAULT NULL            COMMENT '备用字段',
    PRIMARY KEY (ShenQH),
    KEY idx_fagsqb_shenqxh (ShenQXH, ShenQT),
    KEY idx_fagsqb_shenqt (ShenQT, ShenQSJ),
    CONSTRAINT fk_fagsqb_shenqxh FOREIGN KEY (ShenQXH)
        REFERENCES YongHB (XueH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_fagsqb_shenhxh FOREIGN KEY (ShenHXH)
        REFERENCES YongHB (XueH) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '小法官申请表（M7 辅助）';

-- -------------------------------------------------------------
-- 表 12 纠纷投票表 TouPB       （M8 投票模块）
-- -------------------------------------------------------------
CREATE TABLE TouPB (
    TouPH    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '投票号，主码',
    JiuFH    BIGINT UNSIGNED NOT NULL                COMMENT '纠纷号',
    FaGXH    VARCHAR(15)     NOT NULL                COMMENT '法官学号，小法官',
    TouPJL   CHAR(1)         NOT NULL                COMMENT '结论 1支持申请方 2支持被申请方 3证据不足驳回；同一纠纷3人各投一票',
    TouPLY   VARCHAR(200)    NOT NULL                COMMENT '投票理由',
    TouPSJ   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '投票时间',
    BeiZ     VARCHAR(200)    DEFAULT NULL            COMMENT '备用字段',
    PRIMARY KEY (TouPH),
    UNIQUE KEY uk_toupb_jiufh_fagxh (JiuFH, FaGXH),
    KEY idx_toupb_fagxh (FaGXH, TouPSJ),
    CONSTRAINT fk_toupb_jiufh FOREIGN KEY (JiuFH)
        REFERENCES JiuFB (JiuFH) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_toupb_fagxh FOREIGN KEY (FaGXH)
        REFERENCES YongHB (XueH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT ck_toupb_jl CHECK (TouPJL IN ('1', '2', '3'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '纠纷投票表（M8）';

-- -------------------------------------------------------------
-- 表 13 举报信息表 JuBB        （M9 举报模块）
-- -------------------------------------------------------------
CREATE TABLE JuBB (
    JuBH     BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '举报号，主码',
    JuBXH    VARCHAR(15)     NOT NULL                COMMENT '举报学号',
    BeiJBLX  CHAR(1)         NOT NULL                COMMENT '被举报类型 1商品 2用户 3留言 4私信',
    BeiJBH   VARCHAR(20)     NOT NULL                COMMENT '被举报编号，按类型解释，不建外码',
    JuBLX    CHAR(1)         NOT NULL                COMMENT '举报类型 1虚假描述 2违禁物品 3辱骂骚扰 4价格欺诈 5其他',
    JuBSM    VARCHAR(300)    NOT NULL                COMMENT '举报说明',
    ZhengJDZ VARCHAR(200)    DEFAULT NULL            COMMENT '证据地址，多张逗号分隔',
    ChuLT    CHAR(1)         NOT NULL DEFAULT '0'    COMMENT '状态 0待处理 1处理中 2属实已处置 3不属实驳回',
    ChuLXH   VARCHAR(15)     DEFAULT NULL            COMMENT '处理学号，管理员',
    ChuLJG   VARCHAR(100)    DEFAULT NULL            COMMENT '处理结果',
    ChuLSJ   DATETIME        DEFAULT NULL            COMMENT '处理时间',
    JuBSJ    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '举报时间',
    BeiZ     VARCHAR(200)    DEFAULT NULL            COMMENT '备用字段',
    PRIMARY KEY (JuBH),
    KEY idx_jubb_target (BeiJBLX, BeiJBH, ChuLT),
    KEY idx_jubb_chult (ChuLT, JuBSJ),
    KEY idx_jubb_jubxh (JuBXH, JuBSJ),
    CONSTRAINT fk_jubb_jubxh FOREIGN KEY (JuBXH)
        REFERENCES YongHB (XueH) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_jubb_chulxh FOREIGN KEY (ChuLXH)
        REFERENCES YongHB (XueH) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT ck_jubb_beijblx CHECK (BeiJBLX IN ('1', '2', '3', '4')),
    CONSTRAINT ck_jubb_jublx CHECK (JuBLX IN ('1', '2', '3', '4', '5'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '举报信息表（M9）';

-- =============================================================
-- 初始化基础数据（分类树示例，可删）
-- =============================================================
INSERT INTO FenLB (ShangJFenLH, FenLMC, PaiXH) VALUES
    (NULL, '数码电子', 1),
    (NULL, '图书教材', 2),
    (NULL, '生活用品', 3),
    (NULL, '服饰鞋包', 4),
    (NULL, '运动器材', 5);

SET @c_shuma = (SELECT FenLH FROM FenLB WHERE FenLMC = '数码电子' AND ShangJFenLH IS NULL);
SET @c_tushu = (SELECT FenLH FROM FenLB WHERE FenLMC = '图书教材' AND ShangJFenLH IS NULL);

INSERT INTO FenLB (ShangJFenLH, FenLMC, PaiXH) VALUES
    (@c_shuma, '手机', 1),
    (@c_shuma, '笔记本电脑', 2),
    (@c_shuma, '平板与配件', 3),
    (@c_tushu, '教材教辅', 1),
    (@c_tushu, '课外读物', 2);
-- （注：内容由AI生成）
