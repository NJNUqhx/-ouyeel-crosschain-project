package com.ouyeel.bcp.cross.router.protocol;

public interface AccountMethod {
    // 注册请求方法
    String REGISTER_PRIMARY_ACCOUNT = "register_primary_account";
    String INIT_PRIMARY_ACCOUNT = "init_primary_account";

    // 普通用户请求方法
    String GET_PRIMARY_ACCOUNT = "get_primary_account";
    String DELETE_PRIMARY_ACCOUNT = "delete_primary_account";

    String REGISTER_SECONDARY_ACCOUNT = "register_secondary_account";
    String LIST_SECONDARY_ACCOUNT = "list_secondary_account";
    String SET_DEFAULT_SECONDARY_ACCOUNT = "set_default_secondary_account";
    String DELETE_SECONDARY_ACCOUNT = "delete_secondary_account";

    String LIST_CHAIN = "list_chain";

    // 管理员请求方法
    String LIST_ALL_PRIMARY_ACCOUNT = "list_all_primary_account";
    String GET_USER_PRIMARY_ACCOUNT = "get_user_primary_account";
    String DELETE_USER_PRIMARY_ACCOUNT = "delete_user_primary_account";

    String LIST_ALL_SECONDARY_ACCOUNT = "list_all_secondary_account";
    String LIST_USER_SECONDARY_ACCOUNT = "list_user_secondary_account";
    String DELETE_USER_SECONDARY_ACCOUNT = "delete_user_secondary_account";
    String MODE_SECONDARY_ROLE = "mode_secondary_role";

    String LIST_USER_CHAIN = "list_user_chain";
    String ADD_CHAIN = "add_chain";
    String DELETE_CHAIN = "delete_chain";

    // 仅用于测试
    String PRIMARY_ACCOUNT_IDENTITY_VALIDATION = "primary_account_identity_validation";
    String PRIMARY_ACCOUNT_ACCESS_VALIDATION = "primary_account_access_validation";
    String SECONDARY_ACCOUNT_ROLE_VALIDATION = "secondary_account_role_validation";
}
