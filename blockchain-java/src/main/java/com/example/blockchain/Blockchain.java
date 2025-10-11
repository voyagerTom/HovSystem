package com.example.blockchain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Blockchain {
    private final List<Block> chain;
    private final int difficulty;

    public Blockchain(int difficulty) {
        if (difficulty < 0 || difficulty > 8) {
            throw new IllegalArgumentException("difficulty must be between 0 and 8");
        }
        this.difficulty = difficulty;
        this.chain = new ArrayList<>();
        this.chain.add(createGenesisBlock());
    }

    private Block createGenesisBlock() {
        Block genesis = new Block(0, "Genesis", "0");
        genesis.mine(difficulty);
        return genesis;
    }

    public Block getLatestBlock() {
        return chain.get(chain.size() - 1);
    }

    public Block addBlock(String data) {
        int newIndex = chain.size();
        Block previous = getLatestBlock();
        Block newBlock = new Block(newIndex, data, previous.getHash());
        newBlock.mine(difficulty);
        chain.add(newBlock);
        return newBlock;
    }

    public boolean isValid() {
        String targetPrefix = "0".repeat(Math.max(0, difficulty));
        for (int i = 1; i < chain.size(); i++) {
            Block current = chain.get(i);
            Block previous = chain.get(i - 1);

            if (!current.getHash().equals(current.calculateHash())) {
                return false;
            }
            if (!current.getHash().startsWith(targetPrefix)) {
                return false;
            }
            if (!current.getPreviousHash().equals(previous.getHash())) {
                return false;
            }
        }
        return true;
    }

    public List<Block> getBlocks() {
        return Collections.unmodifiableList(chain);
    }

    public int getDifficulty() {
        return difficulty;
    }
}
