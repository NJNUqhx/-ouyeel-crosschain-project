package com.ouyeel.bcp.cross.router.account_manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("secondary_account")
public class SecondaryAccount {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String identity;
    private String pubKey;
    private String secKey;
    private String algType;
    private Integer role;
    private String chainName;
    private Boolean isDefault;
    private String createTime;
    private String updateTime;
}
