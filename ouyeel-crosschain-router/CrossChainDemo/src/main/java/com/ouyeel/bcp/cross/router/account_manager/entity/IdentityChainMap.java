package com.ouyeel.bcp.cross.router.account_manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("identity_chain_map")
public class IdentityChainMap {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String identity;
    private String chainName;
    private String createTime;
    private String updateTime;
}
