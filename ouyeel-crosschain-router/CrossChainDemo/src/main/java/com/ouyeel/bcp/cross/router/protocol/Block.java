package com.ouyeel.bcp.cross.router.protocol;


import java.util.Arrays;
import java.util.Objects;

public class Block {
    private String chainPath;
    private long number;
    private String hash;
    private String[] parentHash;
    private String[] roots;
    private String[] transactionHashs;
    private long timestamp;
    private byte[] bytes;

    public Block() {
    }

    public String getChainPath() {
        return this.chainPath;
    }

    public void setChainPath(String chainPath) {
        this.chainPath = chainPath;
    }

    public long getNumber() {
        return this.number;
    }

    public void setNumber(long number) {
        this.number = number;
    }

    public String getHash() {
        return this.hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public String[] getParentHash() {
        return this.parentHash;
    }

    public void setParentHash(String[] parentHash) {
        this.parentHash = parentHash;
    }

    public String[] getRoots() {
        return this.roots;
    }

    public void setRoots(String[] roots) {
        this.roots = roots;
    }

    public String[] getTransactionHashs() {
        return this.transactionHashs;
    }

    public void setTransactionHashs(String[] transactionHashs) {
        this.transactionHashs = transactionHashs;
    }

    public long getTimestamp() {
        return this.timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public byte[] getBytes() {
        return this.bytes;
    }

    public void setBytes(byte[] bytes) {
        this.bytes = bytes;
    }

    public String toString() {
        return "Block{chainPath='" + this.chainPath + '\'' + ", number=" + this.number + ", hash='" + this.hash + '\'' + ", parentHash=" + Arrays.toString(this.parentHash) + ", roots=" + Arrays.toString(this.roots) + ", transactionHashs=" + Arrays.toString(this.transactionHashs) + ", timestamp=" + this.timestamp + ", bytes=" + Arrays.toString(this.bytes) + '}';
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        } else if (!(o instanceof Block)) {
            return false;
        } else {
            Block block = (Block)o;
            return this.getNumber() == block.getNumber() && this.getTimestamp() == block.getTimestamp() && this.getChainPath().equals(block.getChainPath()) && this.getHash().equals(block.getHash()) && Arrays.equals(this.getParentHash(), block.getParentHash()) && Arrays.equals(this.getRoots(), block.getRoots()) && Arrays.equals(this.getTransactionHashs(), block.getTransactionHashs()) && Arrays.equals(this.getBytes(), block.getBytes());
        }
    }

    public int hashCode() {
        int result = Objects.hash(new Object[]{this.getChainPath(), this.getNumber(), this.getHash(), this.getTimestamp()});
        result = 31 * result + Arrays.hashCode(this.getParentHash());
        result = 31 * result + Arrays.hashCode(this.getRoots());
        result = 31 * result + Arrays.hashCode(this.getTransactionHashs());
        result = 31 * result + Arrays.hashCode(this.getBytes());
        return result;
    }
}
