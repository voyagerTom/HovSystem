import argparse
import json
import os
from typing import Any, Dict

from .blockchain import Blockchain


DEFAULT_DB = os.environ.get("BLOCKCHAIN_DB", os.path.join(os.getcwd(), "blockchain.json"))


def _load_chain(path: str) -> Blockchain:
    return Blockchain.load(path)


def cmd_init(args: argparse.Namespace) -> None:
    path = args.path or DEFAULT_DB
    bc = Blockchain()
    # Ensure a genesis block exists
    if not bc.chain:
        bc.chain.append(Blockchain.create_genesis_block())
    bc.save(path)
    print(f"initialized blockchain at {path}")


def cmd_add(args: argparse.Namespace) -> None:
    path = args.path or DEFAULT_DB
    bc = _load_chain(path)
    data: Dict[str, Any] = {}
    if args.data:
        # parse as JSON if possible, otherwise store raw string
        try:
            data = json.loads(args.data)
        except json.JSONDecodeError:
            data = {"message": args.data}
    if args.kv:
        for kv in args.kv:
            if "=" not in kv:
                raise SystemExit(f"invalid kv pair: {kv} (expected key=value)")
            key, value = kv.split("=", 1)
            data[key] = value
    block = bc.add_block(data)
    bc.save(path)
    print(json.dumps(block.__dict__, ensure_ascii=False, sort_keys=True))


def cmd_verify(args: argparse.Namespace) -> None:
    path = args.path or DEFAULT_DB
    bc = _load_chain(path)
    print("valid" if bc.is_valid() else "invalid")


def cmd_print(args: argparse.Namespace) -> None:
    path = args.path or DEFAULT_DB
    bc = _load_chain(path)
    print(json.dumps(bc.to_dict(), ensure_ascii=False, indent=2, sort_keys=True))


def main() -> None:
    parser = argparse.ArgumentParser(prog="blockchain", description="Simple PoW blockchain CLI")
    parser.add_argument("--path", help="path to blockchain JSON store (default: ./blockchain.json)")

    sub = parser.add_subparsers(dest="command", required=True)

    p_init = sub.add_parser("init", help="initialize chain with genesis block")
    p_init.set_defaults(func=cmd_init)

    p_add = sub.add_parser("add", help="add a new block with data")
    p_add.add_argument("--data", help="JSON string or raw message", default=None)
    p_add.add_argument("--kv", nargs="*", help="extra key=value pairs", default=None)
    p_add.set_defaults(func=cmd_add)

    p_verify = sub.add_parser("verify", help="verify the chain integrity")
    p_verify.set_defaults(func=cmd_verify)

    p_print = sub.add_parser("print", help="print chain as JSON")
    p_print.set_defaults(func=cmd_print)

    args = parser.parse_args()
    args.func(args)


if __name__ == "__main__":
    main()
