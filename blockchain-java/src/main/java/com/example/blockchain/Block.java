package com.example.blockchain;

import java.time.Instant;
import java.util.Objects;

public class Block {
    private final int index;
    private final long timestampEpochSeconds;
    private final String data;
    private final String previousHash;
    private int nonce;
    private String hash;

    public Block(int index, String data, String previousHash) {
        this.index = index;
        this.data = Objects.requireNonNull(data, "data");
        this.previousHash = Objects.requireNonNull(previousHash, "previousHash");
        this.timestampEpochSeconds = Instant.now().getEpochSecond();
        this.nonce = 0;
        this.hash = calculateHash();
    }

    public String calculateHash() {
        String input = index + "|" + timestampEpochSeconds + "|" + data + "|" + previousHash + "|" + nonce;
        return HashUtil.sha256Hex(input);
    }

    public void mine(int difficulty) {
        String targetPrefix = "0".repeat(Math.max(0, difficulty));
        while (!hash.startsWith(targetPrefix)) {
            nonce++;
            hash = calculateHash();
        }
    }

    public int getIndex() { return index; }
    public long getTimestampEpochSeconds() { return timestampEpochSeconds; }
    public String getData() { return data; }
    public String getPreviousHash() { return previousHash; }
    public int getNonce() { return nonce; }
    public String getHash() { return hash; }

    @Override
    public String toString() {
        return "Block{" +
                "index=" + index +
                ", timestamp=" + timestampEpochSeconds +
                ", data='" + data + '\'' +
                ", previousHash='" + previousHash + '\'' +
                ", nonce=" + nonce +
                ", hash='" + hash + '\'' +
                '}';
    }
}
