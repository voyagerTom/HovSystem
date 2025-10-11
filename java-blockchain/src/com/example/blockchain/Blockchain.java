package com.example.blockchain;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Blockchain {
    private final List<Block> chain = new ArrayList<>();
    private final int difficulty;

    public Blockchain(int difficulty) {
        this.difficulty = difficulty;
    }

    public static Block createGenesisBlock() {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("type", "genesis");
        Block genesis = new Block(0, Instant.now().getEpochSecond(), data, "0".repeat(64));
        genesis.seal(); // no PoW required for genesis
        return genesis;
    }

    public Block lastBlock() {
        if (chain.isEmpty()) return null;
        return chain.get(chain.size() - 1);
    }

    public Block addBlock(Map<String, String> data) {
        Block last = lastBlock();
        if (last == null) {
            Block genesis = createGenesisBlock();
            chain.add(genesis);
            last = genesis;
        }
        Block block = new Block(
                last.index + 1,
                Instant.now().getEpochSecond(),
                data,
                last.hash != null ? last.hash : last.computeHash()
        );
        mine(block);
        chain.add(block);
        return block;
    }

    public void mine(Block block) {
        String prefix = "0".repeat(difficulty);
        while (true) {
            block.hash = block.computeHash();
            if (block.hash.startsWith(prefix)) {
                return;
            }
            block.nonce += 1;
        }
    }

    public boolean isValid() {
        if (chain.isEmpty()) return true;
        String prefix = "0".repeat(difficulty);
        for (int i = 0; i < chain.size(); i++) {
            Block b = chain.get(i);
            if (i == 0) {
                // no PoW requirement for genesis, but integrity check
                if (!b.computeHash().equals(b.hash)) return false;
                if (!"0".repeat(64).equals(b.previousHash)) return false;
                continue;
            }
            if (!b.computeHash().equals(b.hash)) return false;
            if (!b.hash.startsWith(prefix)) return false;
            Block prev = chain.get(i - 1);
            String prevHash = prev.hash != null ? prev.hash : prev.computeHash();
            if (!prevHash.equals(b.previousHash)) return false;
        }
        return true;
    }

    public List<Block> getChain() { return chain; }

    public int getDifficulty() { return difficulty; }

    // Simple line-delimited JSON-like format (manual to avoid adding deps)
    public void save(File file) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write("DIFFICULTY=" + difficulty + "\n");
            for (Block b : chain) {
                StringBuilder sb = new StringBuilder();
                sb.append("BLOCK|")
                  .append(b.index).append('|')
                  .append(b.timestampEpochSeconds).append('|')
                  .append(b.previousHash).append('|')
                  .append(b.nonce).append('|')
                  .append(b.hash).append('|');
                boolean first = true;
                for (Map.Entry<String, String> e : b.data.entrySet()) {
                    if (!first) sb.append(';');
                    sb.append(escape(e.getKey())).append('=').append(escape(e.getValue()));
                    first = false;
                }
                bw.write(sb.toString());
                bw.write('\n');
            }
        }
    }

    public static Blockchain load(File file, int defaultDifficulty) throws IOException {
        Blockchain bc = new Blockchain(defaultDifficulty);
        if (!file.exists()) return bc;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("DIFFICULTY=")) {
                    String val = line.substring("DIFFICULTY=".length());
                    // ignore parse errors
                    try { bc.setDifficulty(Integer.parseInt(val)); } catch (Exception ignored) {}
                } else if (line.startsWith("BLOCK|")) {
                    String[] parts = line.split("\\|", -1);
                    // parts: BLOCK|index|ts|prevHash|nonce|hash|k=v;...
                    int index = Integer.parseInt(parts[1]);
                    long ts = Long.parseLong(parts[2]);
                    String prevHash = parts[3];
                    int nonce = Integer.parseInt(parts[4]);
                    String hash = parts[5];
                    Map<String, String> data = new LinkedHashMap<>();
                    if (parts.length > 6) {
                        String kvs = parts[6];
                        if (!kvs.isEmpty()) {
                            String[] pairs = kvs.split(";");
                            for (String p : pairs) {
                                int eq = p.indexOf('=');
                                if (eq > 0) {
                                    String k = unescape(p.substring(0, eq));
                                    String v = unescape(p.substring(eq + 1));
                                    data.put(k, v);
                                }
                            }
                        }
                    }
                    Block b = new Block(index, ts, data, prevHash);
                    b.nonce = nonce;
                    b.hash = hash;
                    bc.chain.add(b);
                }
            }
        }
        return bc;
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("|", "\\|").replace("=", "\\=").replace(";", "\\;");
    }

    private static String unescape(String s) {
        StringBuilder out = new StringBuilder();
        boolean esc = false;
        for (char c : s.toCharArray()) {
            if (esc) { out.append(c); esc = false; }
            else if (c == '\\') { esc = true; }
            else { out.append(c); }
        }
        return out.toString();
    }

    // helper to update difficulty during load
    private void setDifficulty(int d) {
        // reflection avoided; simply ignore if different
        // In this simple demo, difficulty is final-like; we accept file's value only if chain empty
        if (chain.isEmpty()) {
            try {
                java.lang.reflect.Field f = Blockchain.class.getDeclaredField("difficulty");
                f.setAccessible(true);
                f.setInt(this, d);
            } catch (Exception ignored) {}
        }
    }
}
