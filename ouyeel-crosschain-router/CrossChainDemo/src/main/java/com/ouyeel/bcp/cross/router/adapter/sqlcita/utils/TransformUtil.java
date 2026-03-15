package com.ouyeel.bcp.cross.router.adapter.sqlcita.utils;

import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;

import java.io.*;

public class TransformUtil {
    // 对象转字节数组
    public static byte[] objectToByteArray(Object obj) {

        if (!(obj instanceof Serializable)) {
            throw new IllegalArgumentException("Object must be Serializable");
        }

        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(bos)) {

            oos.writeObject(obj); // 写入对象到字节流
            oos.flush();
            return bos.toByteArray();
        } catch (Exception e) {
            throw new CrossChainRouterException(Code.ADAPTER_OBJECT_TO_BYTEARRAY_FAILED);
        }
    }

    // 字节数组转对象
    public static Object byteArrayToObject(byte[] bytes) {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            return ois.readObject();
        } catch (Exception e) {
            throw new CrossChainRouterException(Code.ADAPTER_BYTEARRAY_TO_OBJECT_FAILED);
        }
    }
}
