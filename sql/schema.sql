-- ============================================================
-- 家用点菜系统 DDL
-- Engine: InnoDB  |  Charset: utf8mb4
-- ============================================================

-- 家庭表
CREATE TABLE family (
    id          BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键',
    name        VARCHAR(64)     NOT NULL                 COMMENT '家庭名称',
    invite_code VARCHAR(16)     NOT NULL                 COMMENT '邀请码',
    creator_id  BIGINT          NOT NULL                 COMMENT '创建者用户id',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_invite_code (invite_code),
    KEY idx_creator (creator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='家庭表';


-- 用户表  (openid 由微信侧保证唯一)
CREATE TABLE user (
    id            BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '主键',
    wechat_openid VARCHAR(128)  NOT NULL                 COMMENT '微信openid',
    nickname      VARCHAR(64)   NOT NULL DEFAULT ''      COMMENT '昵称',
    avatar        VARCHAR(512)  NOT NULL DEFAULT ''      COMMENT '头像url',
    create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_openid (wechat_openid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';


-- 用户-家庭 关联表 (多对多)
CREATE TABLE user_family (
    id          BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键',
    user_id     BIGINT          NOT NULL                 COMMENT '用户id',
    family_id   BIGINT          NOT NULL                 COMMENT '家庭id',
    role        TINYINT         NOT NULL DEFAULT 0       COMMENT '角色: 0=成员, 1=管理员',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_family (user_id, family_id),
    KEY idx_family_id (family_id),
    CONSTRAINT fk_uf_user   FOREIGN KEY (user_id)   REFERENCES user(id)   ON DELETE CASCADE,
    CONSTRAINT fk_uf_family FOREIGN KEY (family_id) REFERENCES family(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户-家庭关联表';


-- family.creator_id 外键 (建表时 user 尚不存在，补在此处)
ALTER TABLE family ADD CONSTRAINT fk_family_creator
    FOREIGN KEY (creator_id) REFERENCES user(id) ON DELETE RESTRICT;


-- 菜谱表
CREATE TABLE recipe (
    id            BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '主键',
    name          VARCHAR(128)  NOT NULL                 COMMENT '菜名',
    category      TINYINT       NOT NULL                 COMMENT '分类: 0=荤菜, 1=素菜, 2=汤类, 3=主食',
    image         VARCHAR(512)  NOT NULL DEFAULT ''      COMMENT '图片url',
    steps         JSON          COMMENT                  '做法步骤 JSON',
    ingredients   JSON          COMMENT                  '食材清单 JSON: [{"name":"猪肉","quantity":500,"unit":"g"}]',
    cook_minutes  INT           NOT NULL DEFAULT 0       COMMENT '烹饪时长(分钟)',
    difficulty    TINYINT       NOT NULL DEFAULT 0       COMMENT '难度: 0=简单, 1=中等, 2=困难',
    family_id     BIGINT        NOT NULL                 COMMENT '所属家庭id',
    creator_id    BIGINT        NOT NULL                 COMMENT '创建者id',
    create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_family (family_id),
    KEY idx_category (family_id, category),
    CONSTRAINT fk_recipe_family  FOREIGN KEY (family_id)  REFERENCES family(id) ON DELETE CASCADE,
    CONSTRAINT fk_recipe_creator FOREIGN KEY (creator_id) REFERENCES user(id)   ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜谱表';


-- 点菜记录表
CREATE TABLE order_record (
    id          BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '主键',
    family_id   BIGINT        NOT NULL                 COMMENT '家庭id',
    order_date  DATE          NOT NULL                 COMMENT '点菜日期',
    meal_type   TINYINT       NOT NULL                 COMMENT '餐次: 0=早餐, 1=午餐, 2=晚餐',
    dish_ids    JSON          COMMENT                  '菜品id列表 JSON, 例: [1, 3, 5]',
    orderer_id  BIGINT        NOT NULL                 COMMENT '点菜人id',
    chef_id     BIGINT        DEFAULT NULL             COMMENT '厨师id（家庭成员）',
    status      TINYINT       NOT NULL DEFAULT 0       COMMENT '状态: 0=待处理, 1=已接单, 2=已完成, 3=已取消',
    remark      VARCHAR(256)  NOT NULL DEFAULT ''      COMMENT '备注',
    create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_family_date (family_id, order_date),
    KEY idx_orderer (orderer_id),
    CONSTRAINT fk_order_family  FOREIGN KEY (family_id)  REFERENCES family(id) ON DELETE CASCADE,
    CONSTRAINT fk_order_orderer FOREIGN KEY (orderer_id) REFERENCES user(id)   ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='点菜记录表';


-- 食材清单表
CREATE TABLE shopping_list (
    id              BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '主键',
    family_id       BIGINT        NOT NULL                 COMMENT '家庭id',
    plan_date       DATE          NOT NULL                 COMMENT '采购日期',
    ingredient_name VARCHAR(64)   NOT NULL                 COMMENT '食材名称',
    quantity        DECIMAL(10,2) NOT NULL DEFAULT 0       COMMENT '数量',
    unit            VARCHAR(16)   NOT NULL DEFAULT ''      COMMENT '单位 (斤/个/瓶/袋...)',
    is_purchased    TINYINT       NOT NULL DEFAULT 0       COMMENT '是否已购: 0=否, 1=是',
    order_id        BIGINT        DEFAULT NULL             COMMENT '关联订单id',
    create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_family_date (family_id, plan_date),
    KEY idx_order (order_id),
    CONSTRAINT fk_sl_family FOREIGN KEY (family_id) REFERENCES family(id) ON DELETE CASCADE,
    CONSTRAINT fk_sl_order  FOREIGN KEY (order_id)  REFERENCES order_record(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='食材清单表';
