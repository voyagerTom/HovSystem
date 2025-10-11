from __future__ import annotations

import hashlib
import json
from dataclasses import dataclass, asdict
from typing import Any, Dict, Optional


@dataclass
class Block:
    index: int
    timestamp: float
    data: Dict[str, Any]
    previous_hash: str
    nonce: int = 0
    hash: Optional[str] = None

    def compute_hash(self) -> str:
        # Only include fields that influence hashing, excluding the hash field itself
        block_dict = asdict(self)
        block_dict.pop("hash", None)
        # Ensure stable key order to produce deterministic hash
        encoded = json.dumps(block_dict, sort_keys=True, separators=(",", ":")).encode()
        return hashlib.sha256(encoded).hexdigest()

    def seal(self) -> None:
        self.hash = self.compute_hash()

    def to_json(self) -> str:
        return json.dumps(asdict(self), sort_keys=True)

    @staticmethod
    def from_json(raw: str) -> Block:
        loaded = json.loads(raw)
        return Block(**loaded)
