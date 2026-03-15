package com.ouyeel.bcp.cross.router.account_manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("primary_account")
public class PrimaryAccount {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String identity;
    private String pubKey;
    private String priKey;
    private Boolean isAdmin;
    private String createTime;
    private String updateTime;
}
