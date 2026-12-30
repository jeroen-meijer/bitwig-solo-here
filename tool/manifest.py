"""Rebuild SoloHere's hook metadata from the Patchbay mod kit output."""

import json
import re
import sys
from pathlib import Path


def main(manifest_path: str, hooks_path: str) -> None:
    manifest = json.loads(Path(manifest_path).read_text(encoding="utf-8"))
    kit = json.loads(Path(hooks_path).read_text(encoding="utf-8"))
    helper, = kit["hook_classes"]
    if kit.get("fields"):
        sys.exit("SoloHere does not support injected fields")
    targets = {}

    def target_id(target: dict) -> str:
        raw = target.get("class") or f'{target["owner"]}.{target["name"]}'
        base = re.sub(r"[^A-Za-z0-9_.-]", "", raw.replace("/", ".").replace("$", "_"))
        name = base
        suffix = 2
        while name in targets and targets[name] != target:
            name = f"{base}-{suffix}"
            suffix += 1
        targets[name] = target
        return name

    hooks = []
    for hook in kit["hooks"]:
        if hook["transform"] not in {"INSERT_AT_ENTRY", "REPLACE_INVOKE"}:
            sys.exit(f'Unsupported hook type for {hook["id"]}')
        entry = {
            "id": hook["id"],
            "target": target_id(hook["target"]),
            "transform": hook["transform"],
        }
        if "match" in hook:
            match = hook["match"]
            entry["match"] = {
                "opcode": match["opcode"],
                "target": target_id(match["target"]),
                "occurrence": match["occurrence"],
            }
        entry["bridge"] = hook["bridge"]
        hooks.append(entry)

    manifest["helper"] = {"jar": "helper.jar", "class": helper}
    manifest["targets"] = targets
    manifest["hooks"] = hooks
    manifest["opens"] = sorted(target_id(item) for item in kit["access"])
    print(json.dumps(manifest, indent=2))


if __name__ == "__main__":
    main(*sys.argv[1:])
