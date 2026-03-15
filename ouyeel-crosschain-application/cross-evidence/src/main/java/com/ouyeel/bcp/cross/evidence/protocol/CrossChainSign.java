package com.ouyeel.bcp.cross.evidence.protocol;

public interface CrossChainSign {
    /**
     * 准备待签名的原始数据
     * @return 明文数据
     */
    String prepareSigningData();

    /**
     * 获取已签名的加密数据
     * @return 密文数据
     */
    byte[] retrieveSignedData();

    /**
     * 获取发送者
     * @return 发送者
     */
    String getSender();

    /**
     * 获取操作类型
     * @return 操作类型
     */
    Integer getType();
}
