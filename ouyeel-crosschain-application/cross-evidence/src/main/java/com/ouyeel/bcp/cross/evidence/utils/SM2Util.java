package com.ouyeel.bcp.cross.evidence.utils;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.security.*;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

public class SM2Util {
    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    // 生成公私密钥对
    public static KeyPair generateKeyPair() throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("EC", new BouncyCastleProvider());
        ECGenParameterSpec ecSpec = new ECGenParameterSpec("sm2p256v1");
        keyPairGenerator.initialize(ecSpec, new SecureRandom());
        return keyPairGenerator.generateKeyPair();
    }


    public static PublicKey stringToPublicKey(String publicKeyStr) throws Exception {
        byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyStr);
        KeyFactory keyFactory = KeyFactory.getInstance("EC", "BC");
        return keyFactory.generatePublic(new X509EncodedKeySpec(publicKeyBytes));
    }

    public static PrivateKey stringToPrivateKey(String privateKeyStr) throws Exception {
        byte[] privateKeyBytes = Base64.getDecoder().decode(privateKeyStr);
        KeyFactory keyFactory = KeyFactory.getInstance("EC", "BC");
        return keyFactory.generatePrivate(new PKCS8EncodedKeySpec(privateKeyBytes));
    }

    public static byte[] signData(PrivateKey privateKey, String message) throws Exception {
        Signature signature = Signature.getInstance("SM3WithSM2", "BC");
        signature.initSign(privateKey);
        signature.update(message.getBytes());
        return signature.sign();
    }

    public static byte[] signData(String privateKeyStr, String message) throws Exception {
        // 将私钥字符串解码为 PrivateKey 对象
        PrivateKey privateKey = stringToPrivateKey(privateKeyStr);

        Signature signature = Signature.getInstance("SM3WithSM2", "BC");
        signature.initSign(privateKey);
        signature.update(message.getBytes());
        return signature.sign();
    }

    public static byte[] signData(String privateKeyStr, Object object) throws Exception {
        // 将对象序列化为字节数组
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try (ObjectOutputStream objectOutputStream = new ObjectOutputStream(byteArrayOutputStream)) {
            objectOutputStream.writeObject(object);
        }

        // 将私钥字符串解码为 PrivateKey 对象
        PrivateKey privateKey = stringToPrivateKey(privateKeyStr);

        Signature signature = Signature.getInstance("SM3WithSM2", "BC");
        signature.initSign(privateKey);
        signature.update(byteArrayOutputStream.toByteArray());
        return signature.sign();
    }


    public static boolean verifySignature(String publicKeyStr, Object object, byte[] signedData) throws Exception {
        // 将对象序列化为字节数组
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try (ObjectOutputStream objectOutputStream = new ObjectOutputStream(byteArrayOutputStream)) {
            objectOutputStream.writeObject(object);
        }

        // 将公钥字符串解码为 PublicKey 对象
        PublicKey publicKey = stringToPublicKey(publicKeyStr);

        Signature signature = Signature.getInstance("SM3WithSM2", "BC");
        signature.initVerify(publicKey);
        signature.update(byteArrayOutputStream.toByteArray());
        return signature.verify(signedData);
    }


    public static boolean verifySignature(String publicKeyStr, String message, byte[] signedData) throws Exception {
        // 将公钥字符串解码为字节数组
        PublicKey publicKey = stringToPublicKey(publicKeyStr);
        Signature signature = Signature.getInstance("SM3WithSM2", "BC");
        signature.initVerify(publicKey);
        signature.update(message.getBytes());
        return signature.verify(signedData);
    }

    public static List<String> generateAccountKeyPair() throws Exception {
        KeyPair keyPair = generateKeyPair();
        PublicKey publicKey = keyPair.getPublic();
        PrivateKey privateKey = keyPair.getPrivate();
        return Arrays.asList(
                Base64.getEncoder().encodeToString(publicKey.getEncoded()),
                Base64.getEncoder().encodeToString(privateKey.getEncoded())
        );
    }
}

