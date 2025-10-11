package com.example.blockchain;

public class Main {
    public static void main(String[] args) {
        int difficulty = 4; // adjust to change mining time
        Blockchain blockchain = new Blockchain(difficulty);

        System.out.println("Mining blocks with difficulty: " + difficulty);
        for (int i = 1; i <= 3; i++) {
            String data = "Transaction set #" + i;
            long start = System.currentTimeMillis();
            var block = blockchain.addBlock(data);
            long elapsed = System.currentTimeMillis() - start;
            System.out.println("Mined block #" + block.getIndex() + " in " + elapsed + " ms: " + block.getHash());
        }

        System.out.println("\nChain valid? " + blockchain.isValid());
        System.out.println("\nFull chain:");
        for (var block : blockchain.getBlocks()) {
            System.out.println(block);
        }
    }
}
