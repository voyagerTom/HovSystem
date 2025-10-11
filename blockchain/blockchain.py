from __future__ import annotations

import json
import os
import time
from typing import Any, Dict, List, Optional

from .block import Block


class Blockchain:
    def __init__(self, difficulty: int = 3) -> None:
        self.chain: List[Block] = []
        self.difficulty = difficulty

    @staticmethod
    def create_genesis_block() -> Block:
        genesis = Block(
            index=0,
            timestamp=time.time(),
            data={"type": "genesis"},
            previous_hash="0" * 64,
            nonce=0,
        )
        genesis.hash = genesis.compute_hash()
        return genesis

    def last_block(self) -> Optional[Block]:
        if not self.chain:
            return None
        return self.chain[-1]

    def add_block(self, data: Dict[str, Any]) -> Block:
        last = self.last_block()
        if last is None:
            new_block = self.create_genesis_block()
            self.chain.append(new_block)
            last = new_block
        block = Block(
            index=last.index + 1,
            timestamp=time.time(),
            data=data,
            previous_hash=last.hash or last.compute_hash(),
        )
        self.mine(block)
        self.chain.append(block)
        return block

    def mine(self, block: Block) -> None:
        prefix = "0" * self.difficulty
        while True:
            block.hash = block.compute_hash()
            if block.hash.startswith(prefix):
                return
            block.nonce += 1

    def is_valid(self) -> bool:
        if not self.chain:
            return True
        prefix = "0" * self.difficulty
        for i, block in enumerate(self.chain):
            if i == 0:
                # Genesis block: ensure integrity and correct previous hash, but skip PoW
                if block.hash != block.compute_hash():
                    return False
                if block.previous_hash != "0" * 64:
                    return False
                continue
            # Validate proof-of-work for non-genesis blocks
            if block.hash != block.compute_hash() or not (block.hash or "").startswith(prefix):
                return False
            prev = self.chain[i - 1]
            if block.previous_hash != (prev.hash or prev.compute_hash()):
                return False
        return True

    def to_dict(self) -> Dict[str, Any]:
        return {
            "difficulty": self.difficulty,
            "chain": [block.__dict__ for block in self.chain],
        }

    @staticmethod
    def from_dict(data: Dict[str, Any]) -> "Blockchain":
        bc = Blockchain(difficulty=data.get("difficulty", 3))
        for b in data.get("chain", []):
            bc.chain.append(Block(**b))
        return bc

    def save(self, path: str) -> None:
        with open(path, "w", encoding="utf-8") as f:
            json.dump(self.to_dict(), f, ensure_ascii=False, sort_keys=True)

    @staticmethod
    def load(path: str) -> "Blockchain":
        if not os.path.exists(path):
            return Blockchain()
        with open(path, "r", encoding="utf-8") as f:
            return Blockchain.from_dict(json.load(f))
