package com.example.blockchain;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class Cli {
    private static final String DEFAULT_PATH = new File("blockchain.txt").getAbsolutePath();

    private static void usage() {
        System.out.println("Usage: java com.example.blockchain.Cli <command> [options]\n" +
                "Commands:\n" +
                "  init [--path PATH]\n" +
                "  add [--path PATH] [--data k=v ...]\n" +
                "  verify [--path PATH]\n" +
                "  print [--path PATH]\n");
    }

    public static void main(String[] args) throws IOException {
        if (args.length == 0) { usage(); return; }
        String cmd = args[0];
        String path = DEFAULT_PATH;

        // simple arg parsing
        for (int i = 1; i < args.length; i++) {
            if ("--path".equals(args[i]) && i + 1 < args.length) {
                path = args[++i];
            }
        }
        File store = new File(path);

        switch (cmd) {
            case "init": {
                Blockchain bc = new Blockchain(3);
                if (bc.getChain().isEmpty()) {
                    bc.getChain().add(Blockchain.createGenesisBlock());
                }
                bc.save(store);
                System.out.println("initialized blockchain at " + store.getAbsolutePath());
                break;
            }
            case "add": {
                Blockchain bc = Blockchain.load(store, 3);
                Map<String, String> data = new LinkedHashMap<>();
                for (int i = 1; i < args.length; i++) {
                    if ("--path".equals(args[i])) { i++; continue; }
                    String token = args[i];
                    int eq = token.indexOf('=');
                    if (eq > 0) {
                        data.put(token.substring(0, eq), token.substring(eq + 1));
                    }
                }
                Block b = bc.addBlock(data);
                bc.save(store);
                System.out.println("added block index=" + b.index + " hash=" + b.hash);
                break;
            }
            case "verify": {
                Blockchain bc = Blockchain.load(store, 3);
                System.out.println(bc.isValid() ? "valid" : "invalid");
                break;
            }
            case "print": {
                Blockchain bc = Blockchain.load(store, 3);
                System.out.println("difficulty=" + bc.getDifficulty());
                for (Block b : bc.getChain()) {
                    System.out.println("BLOCK index=" + b.index + " ts=" + b.timestampEpochSeconds +
                            " prev=" + b.previousHash + " nonce=" + b.nonce + " hash=" + b.hash +
                            " data=" + b.data);
                }
                break;
            }
            default:
                usage();
        }
    }
}
