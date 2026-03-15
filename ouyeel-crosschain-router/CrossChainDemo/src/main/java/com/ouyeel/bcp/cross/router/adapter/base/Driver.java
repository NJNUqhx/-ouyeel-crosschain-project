package com.ouyeel.bcp.cross.router.adapter.base;

import com.ouyeel.bcp.cross.router.protocol.*;


public interface Driver {
    void start() throws RuntimeException;

    void stop() throws RuntimeException;

    void sendTransaction(Account var1, Transaction var2, ReceiptCallback var3);

    void call(Account var1, CallRequest var2, CallResponseCallback var3);

    void getTransactionReceipt(String var1, ReceiptCallback var2);

    void getBlockByHash(String var1, BlockCallback var2);

    void getBlockByNumber(long var1, BlockCallback var3);

    long getBlockNumber();

    String getType();

    String getSignatureType();

    void listResources(ResourcesCallback var1);


    public interface ResourcesCallback {
        void onResponse(int var1, String var2, Resource[] var3);
    }

    public interface BlockCallback {
        void onResponse(int var1, String var2, Block var3);
    }

    public interface CallResponseCallback {
        void onResponse(int var1, String var2, CallResponse var3);
    }

    public interface ReceiptCallback {
        void onResponse(int var1, String var2, Receipt var3);
    }

}
