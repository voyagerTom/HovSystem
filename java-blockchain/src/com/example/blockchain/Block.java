package com.example.blockchain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class Block {
    public final int index;
    public final long timestampEpochSeconds;
    public final Map<String, String> data; // simple string map for demo
    public final String previousHash;

    public int nonce;
    public String hash; // computed

    public Block(int index, long timestampEpochSeconds, Map<String, String> data, String previousHash) {
        this.index = index;
        this.timestampEpochSeconds = timestampEpochSeconds;
        this.data = new LinkedHashMap<>(data);
        this.previousHash = previousHash;
        this.nonce = 0;
        this.hash = null;
    }

    public String computeHash() {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            StringBuilder sb = new StringBuilder();
            sb.append(index).append('|')
              .append(timestampEpochSeconds).append('|')
              .append(previousHash).append('|')
              .append(nonce).append('|');
            // deterministic iteration
            for (Map.Entry<String, String> e : data.entrySet()) {
                sb.append(e.getKey()).append('=').append(e.getValue()).append(';');
            }
            byte[] encoded = digest.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            return toHex(encoded);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public void seal() {
        this.hash = computeHash();
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Block block = (Block) o;
        return index == block.index &&
                timestampEpochSeconds == block.timestampEpochSeconds &&
                nonce == block.nonce &&
                Objects.equals(data, block.data) &&
                Objects.equals(previousHash, block.previousHash) &&
                Objects.equals(hash, block.hash);
    }

    @Override
    public int hashCode() {
        return Objects.hash(index, timestampEpochSeconds, data, previousHash, nonce, hash);
    }
}
