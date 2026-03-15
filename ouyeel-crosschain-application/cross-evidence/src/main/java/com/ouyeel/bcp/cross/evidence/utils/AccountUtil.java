package com.ouyeel.bcp.cross.evidence.utils;

import com.ouyeel.bcp.cross.evidence.common.constants.Code;

import com.ouyeel.bcp.cross.evidence.common.exception.CrossChainRouterException;
import com.ouyeel.bcp.cross.evidence.protocol.CrossChainSign;

import java.util.Base64;
import java.util.List;


public class AccountUtil {
    /**
     * 私钥签名
     *
     * @param privateKeyStr 私钥字符串
     * @param object        需要加密的对象
     * @return 签名数据
     */
    public static byte[] signData(String privateKeyStr, Object object) {
        if (object instanceof CrossChainSign) {
            try {
                return SM2Util.signData(privateKeyStr, ((CrossChainSign) object).prepareSigningData());
            } catch (Exception e) {
                throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_SIGN_DATA_FAILED.getCode(), Code.ACCOUNT_MANAGER_SIGN_DATA_FAILED.getMessage());
            }
        } else {
            throw new CrossChainRouterException(Code.OBJECT_NOT_INSTANCEOF_CROSSCHAINSIGN.getCode(), Code.OBJECT_NOT_INSTANCEOF_CROSSCHAINSIGN.getMessage());
        }
    }

    /**
     * 公钥验签
     *
     * @param publicKeyStr 公钥字符串
     * @param object       等待验签的对象
     * @return 验签状态
     */
    public static boolean verifySignature(String publicKeyStr, Object object) {
        if (object instanceof CrossChainSign) {
            try {
                return SM2Util.verifySignature(publicKeyStr, ((CrossChainSign) object).prepareSigningData(), ((CrossChainSign) object).retrieveSignedData());
            } catch (Exception e) {
                throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_VERIFY_SIGNATURE_FAILED.getCode(), Code.ACCOUNT_MANAGER_VERIFY_SIGNATURE_FAILED.getMessage());
            }
        } else {
            // 此处应当抛出异常
            throw new CrossChainRouterException(Code.OBJECT_NOT_INSTANCEOF_CROSSCHAINSIGN.getCode(), Code.OBJECT_NOT_INSTANCEOF_CROSSCHAINSIGN.getMessage());
        }
    }

    /**
     * 验签
     * @param publicKeyStr 公钥字符串
     * @param message 原始信息
     * @param signedData 签名数据
     * @return 验签状态
     */
    public static boolean verifySignature(String publicKeyStr, String message, byte[] signedData){
        try {
            return SM2Util.verifySignature(publicKeyStr, message, signedData);
        } catch (Exception e) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_VERIFY_SIGNATURE_FAILED.getCode(), Code.ACCOUNT_MANAGER_VERIFY_SIGNATURE_FAILED.getMessage());
        }
    }

    /**
     * 生成公私钥对
     * @return 公私钥对
     */
    public static List<String> generateKeyPair() {
        try {
            return SM2Util.generateAccountKeyPair();
        } catch (Exception e) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_GENERATE_KEY_PAIR_FAILED.getCode(), Code.ACCOUNT_MANAGER_GENERATE_KEY_PAIR_FAILED.getMessage());
        }
    }

    /**
     * 签名
     * @param privateKeyStr 私钥
     * @param data 需要签名的数据
     * @return 签名后的数据
     */
    public static byte[] encryptData(String privateKeyStr, String data){
        try{
            return SM2Util.signData(privateKeyStr, data);
        } catch (Exception e) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_ENCRYPT_DATA_FAILED.getCode(), Code.ACCOUNT_MANAGER_ENCRYPT_DATA_FAILED.getMessage());
        }
    }

    /**
     * 验签
     * @param publicKeyStr 公钥
     * @param originalData 原始数据
     * @param signedData 签名后的数据
     * @return 验签结果
     */
    public static boolean decryptData(String publicKeyStr, String originalData, byte[] signedData){
        try{
            return SM2Util.verifySignature(publicKeyStr, originalData, signedData);
        } catch (Exception e) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_DECRYPT_DATA_FAILED.getCode(), Code.ACCOUNT_MANAGER_DECRYPT_DATA_FAILED.getMessage());
        }
    }


    /**
     * 将 byte 数组编码为 base64 字符串
     * @param byteArray  byte 数组
     * @return base64 字符串
     */
    public static String encodeByteArray(byte[] byteArray){
        return Base64.getEncoder().encodeToString(byteArray);
    }

    /**
     * 将 base64 字符串解码为 byte 数组
     * @param base64String base64 字符串
     * @return byte 数组
     */
    public static byte[] decodeByteArray(String base64String){
        return Base64.getDecoder().decode(base64String);
    }
}

