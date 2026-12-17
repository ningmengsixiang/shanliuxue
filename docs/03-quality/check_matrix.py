#!/usr/bin/env python3
"""校验全链路文档体系的验收矩阵。

用法：
    python3 scripts/check_matrix.py docs/03-quality/MATRIX.csv
    python3 scripts/check_matrix.py docs/03-quality/MATRIX.csv --docs docs
    python3 scripts/check_matrix.py docs/03-quality/MATRIX.csv --docs docs --stage frozen

检查项：
1. 表头包含 13 个必需列；
2. 必填字段非空，取值合法；
3. 通过/失败行必须有证据与执行信息，失败行必须有原因；
4. 每个 REQ 至少一行 core=是；NFR 行不受核心约束，但必须有 TC；
5. 每个 REQ 行必须有 sc_id；NFR 行可没有 BDD 场景；
6. 每个 SC 至少一个 TC；
7. 不要求全局单一 spec_version：矩阵行按行记录版本，历史行可保留旧版本，但版本必须能解析；
8. 同一版本内 (req_id, sc_id, tc_id) 不重复；跨版本复验允许新增行；
9. result=不适用 必须写 failure_reason；frozen 档 REQ 行无 us_id 时必须在 failure_reason 说明；
10. 传入 --docs 时做悬挂检查：draft 只告警，frozen 视为错误；frozen 要求 SC 有 .feature 标签、TC 有标题或文件名、frozen 必须提供 --docs。
11. frozen 只对“当前版本行”做严格定义检查；历史行可引用已废止对象，不参与 strict 检查。当前版本用 --version 指定，省略时取矩阵中的最高版本。

退出码：0 通过；1 有错误；2 文件/参数错误。
仅用标准库，便于直接放进 CI。
"""

from __future__ import annotations

import argparse
import csv
import re
import sys
from pathlib import Path

REQUIRED_COLUMNS = [
    "req_id",
    "us_id",
    "sc_id",
    "api_id",
    "tc_id",
    "priority",
    "core",
    "result",
    "evd_id",
    "spec_version",
    "executor",
    "executed_at",
    "failure_reason",
]
REQUIRED_VALUES = ["req_id", "tc_id", "priority", "result", "spec_version"]
RESULTS = {"未执行", "通过", "失败", "阻塞", "不适用"}
CORES = {"是", "否"}
REQ_PREFIXES = ("REQ-", "NFR-")
VERSION_RE = re.compile(r"^\d+\.\d+\.\d+(-draft)?$")


def version_key(value: str) -> tuple[int, int, int]:
    parts = value.split("-", 1)[0].split(".")
    return tuple(int(part) for part in parts)  # type: ignore[return-value]
API_ID_RE = re.compile(r"^API-[A-Z0-9]+(-[A-Z0-9]+)*$")
EVD_ID_RE = re.compile(r"^EVD-\d{3,}$")
API_DEF_RE = re.compile(r"x-api-id:\s*\"?([A-Za-z0-9-]+)", re.IGNORECASE)
EVD_DEF_RE = re.compile(r"evd_id:\s*\"?([A-Za-z0-9-]+)", re.IGNORECASE)
PRIORITIES = {"P0", "P1", "P2"}
ID_RE = re.compile(
    r"\b(REQ|NFR|US|SC|TK|TC|EVD|CR|RISK|REL|DATA|ADR|DOC|CLAR|API|PRD|BDD|CONST|CHARTER|MRD|BRD|"
    r"PDD|UI|SDD|TDD|ACCEPT|SUBMIT|OPS|MATRIX|GAP|INV|MIG|IDREG|PROFILE|PACKAGE|STANDARDS|SELFCHECK)-[A-Z0-9-]+\b",
    re.IGNORECASE,
)
FEATURE_TAG_RE = re.compile(r"@(sc|req)-(\d{3,4})\b", re.IGNORECASE)
TC_DEF_RE = re.compile(r"(?m)^\s{0,3}#{1,6}\s*(TC-\d{3,4})\b|^\s*(TC-\d{3,4})\b")
TEXT_SUFFIXES = {".md", ".markdown", ".feature", ".yaml", ".yml", ".json", ".txt"}
# 规划/导航/登记类文件会列出尚未定义的 ID，不能作为“定义存在”的证据
SKIP_DEFINITION_PREFIXES = (
    "PACKAGE", "PROFILE", "STANDARDS", "INV", "GAP", "MIG", "IDREG", "SELFCHECK",
    "README", "AGENTS", "MATRIX", "DIFF", "ACCEPT", "ROADMAP", "RISK", "CHANGELOG",
    "ARCHIVE", "HISTORY",
)

errors: list[str] = []
warnings: list[str] = []


def err(message: str) -> None:
    errors.append(message)


def warn(message: str) -> None:
    warnings.append(message)


def read_rows(path: Path) -> tuple[list[str], list[dict[str, str]]]:
    with path.open("r", encoding="utf-8-sig", newline="") as handle:
        reader = csv.DictReader(handle)
        header = reader.fieldnames or []
        rows = [{(key or "").strip(): (value or "").strip() for key, value in row.items()} for row in reader]
    return header, rows


def check_header(header: list[str]) -> None:
    missing = [column for column in REQUIRED_COLUMNS if column not in header]
    if missing:
        err(f"缺少必需列: {', '.join(missing)}")
    extra = [column for column in header if column not in REQUIRED_COLUMNS]
    if extra:
        warn(f"存在额外列（不会被校验）: {', '.join(extra)}")


def check_rows(rows: list[dict[str, str]], stage: str, current_version: str | None) -> None:
    if not rows:
        err("矩阵为空")
        return

    seen: set[tuple[str, str, str, str]] = set()
    versions: set[str] = set()

    for index, row in enumerate(rows, start=2):
        where = f"第 {index} 行"
        is_current = current_version is None or row.get("spec_version") == current_version
        for column in REQUIRED_VALUES:
            if not row.get(column):
                err(f"{where}: {column} 不能为空")
        req_id = row.get("req_id", "")
        if req_id and not req_id.startswith(REQ_PREFIXES):
            err(f"{where}: req_id 必须以 REQ- 或 NFR- 开头，当前为 {req_id!r}")
        if req_id.startswith("REQ-") and not row.get("sc_id"):
            err(f"{where}: REQ 行必须有 sc_id")
        for api_id in (part.strip() for part in row.get("api_id", "").split(";")):
            if api_id and not API_ID_RE.match(api_id):
                warn(f"{where}: api_id 建议使用 API-<资源>-<动作> 格式，当前为 {api_id!r}")
        if row.get("evd_id") and not EVD_ID_RE.match(row["evd_id"]):
            warn(f"{where}: evd_id 建议使用 EVD-<三位序号> 格式，当前为 {row['evd_id']!r}")
        if row.get("spec_version") and not VERSION_RE.match(row["spec_version"]):
            err(f"{where}: spec_version 必须是 x.y.z（可带 -draft），当前为 {row['spec_version']!r}")
        if stage == "frozen" and row.get("spec_version", "").endswith("-draft"):
            err(f"{where}: frozen 档不允许 -draft 版本")
        if row.get("core") and row["core"] not in CORES:
            err(f"{where}: core 必须是 是/否，当前为 {row['core']!r}")
        if row.get("priority") and row["priority"] not in PRIORITIES:
            err(f"{where}: priority 必须是 P0/P1/P2，当前为 {row['priority']!r}")
        if row.get("result") and row["result"] not in RESULTS:
            err(f"{where}: result 取值非法: {row['result']!r}")
        if row.get("spec_version"):
            versions.add(row["spec_version"])
        if row.get("result") in {"通过", "失败"}:
            for column in ("evd_id", "executor", "executed_at"):
                if not row.get(column):
                    err(f"{where}: result={row['result']} 时 {column} 不能为空")
        if row.get("result") in {"失败", "不适用", "阻塞"} and not row.get("failure_reason"):
            err(f"{where}: result={row['result']} 时 failure_reason 不能为空")
        if stage == "frozen" and is_current and not row.get("core"):
            err(f"{where}: frozen 档当前版本行 core 不能为空")
        if stage == "frozen" and is_current and req_id.startswith("REQ-") and not row.get("us_id") and not row.get("failure_reason"):
            err(f"{where}: frozen 档当前版本 REQ 行必须有 us_id；无故事时在 failure_reason 写明理由")
        key = (row.get("req_id", ""), row.get("sc_id", ""), row.get("tc_id", ""), row.get("spec_version", ""))
        if key in seen:
            err(f"{where}: 同一版本内重复行 {key}")
        seen.add(key)

    if len(versions) > 1:
        warn(f"矩阵包含多个 spec_version（历史行允许）: {', '.join(sorted(versions))}")

    reqs = {row.get("req_id", "") for row in rows if row.get("req_id", "").startswith("REQ-")}
    core_reqs = {row.get("req_id", "") for row in rows if row.get("req_id", "").startswith("REQ-") and row.get("core") == "是"}
    if stage == "frozen":
        current_reqs = {row.get("req_id", "") for row in rows if row.get("req_id", "").startswith("REQ-") and (current_version is None or row.get("spec_version") == current_version)}
        current_core = {row.get("req_id", "") for row in rows if row.get("req_id", "").startswith("REQ-") and row.get("core") == "是" and (current_version is None or row.get("spec_version") == current_version)}
        for req in sorted(current_reqs - current_core):
            err(f"REQ {req} 在当前版本没有 core=是 的行")

    scs = {row.get("sc_id", "") for row in rows if row.get("sc_id")}
    for sc in sorted(scs):
        if not any(row.get("sc_id") == sc and row.get("tc_id") for row in rows):
            err(f"SC {sc} 没有对应用例")


def collect_definitions(docs: Path) -> tuple[set[str], set[str], set[str]]:
    text_ids: set[str] = set()
    feature_tags: set[str] = set()
    tc_defs: set[str] = set()
    api_defs: set[str] = set()
    evd_defs: set[str] = set()
    for path in docs.rglob("*"):
        if not path.is_file() or path.suffix.lower() not in TEXT_SUFFIXES:
            continue
        if path.name.upper().startswith(SKIP_DEFINITION_PREFIXES):
            continue
        try:
            text = path.read_text(encoding="utf-8", errors="ignore")
        except OSError as exc:  # pragma: no cover - 权限/IO 异常直接跳过
            warn(f"无法读取 {path}: {exc}")
            continue
        text_ids.update(match.group(0).upper() for match in ID_RE.finditer(text))
        api_defs.update(match.group(1).upper() for match in API_DEF_RE.finditer(text))
        evd_defs.update(match.group(1).upper() for match in EVD_DEF_RE.finditer(text))
        if path.suffix.lower() == ".feature":
            for prefix, number in FEATURE_TAG_RE.findall(text):
                feature_tags.add(f"{prefix.upper()}-{number}")
        for left, right in TC_DEF_RE.findall(text):
            value = left or right
            if value:
                tc_defs.add(value.upper())
        for match in re.finditer(r"TC-\d{3,4}", path.name.upper()):
            tc_defs.add(match.group(0))
        for match in re.finditer(r"EVD-\d{3,4}", path.name.upper()):
            evd_defs.add(match.group(0))
    return text_ids, feature_tags, tc_defs, api_defs, evd_defs


def check_dangling(rows: list[dict[str, str]], docs: Path, stage: str, current_version: str | None) -> None:
    text_ids, feature_tags, tc_defs, api_defs, evd_defs = collect_definitions(docs)
    referenced: dict[str, set[str]] = {"req_id": set(), "us_id": set(), "sc_id": set(), "tc_id": set(), "evd_id": set(), "api_id": set()}
    for row in rows:
        if stage == "frozen" and current_version is not None and row.get("spec_version") != current_version:
            continue
        for column in referenced:
            for value in (part.strip() for part in row.get(column, "").split(";")):
                if value:
                    referenced[column].add(value.upper())

    def missing_for(column: str, values: set[str]) -> set[str]:
        if column == "sc_id" and stage == "frozen":
            return values - feature_tags
        if column == "tc_id" and stage == "frozen":
            return values - tc_defs
        if column == "api_id" and stage == "frozen":
            return values - api_defs
        if column == "evd_id" and stage == "frozen":
            return values - evd_defs
        return values - text_ids

    for column, values in referenced.items():
        for value in sorted(missing_for(column, values)):
            message = f"悬挂 ID: {value}（{column}）在 {docs} 下未找到定义"
            if stage == "frozen":
                err(message)
            else:
                warn(message)


def main(argv: list[str]) -> int:
    parser = argparse.ArgumentParser(description="校验验收矩阵")
    parser.add_argument("matrix", type=Path, help="矩阵 CSV 路径")
    parser.add_argument("--docs", type=Path, default=None, help="文档根目录（启用悬挂检查）")
    parser.add_argument("--stage", choices=("draft", "frozen"), default="draft", help="draft 只告警悬挂；frozen 将悬挂视为错误")
    parser.add_argument("--version", default=None, help="当前基线 spec_version；frozen 只对该版本行做严格定义检查，省略时取最高版本")
    args = parser.parse_args(argv)

    if not args.matrix.is_file():
        print(f"找不到矩阵文件: {args.matrix}", file=sys.stderr)
        return 2
    if args.docs is not None and not args.docs.is_dir():
        print(f"找不到文档目录: {args.docs}", file=sys.stderr)
        return 2
    if args.stage == "frozen" and args.docs is None:
        print("frozen 档必须提供 --docs 做悬挂检查", file=sys.stderr)
        return 2

    header, rows = read_rows(args.matrix)
    versions = {row.get("spec_version", "") for row in rows if row.get("spec_version")}
    current_version = args.version or (max(versions, key=version_key) if versions else None)
    if args.stage == "frozen" and len(versions) > 1:
        print(f"提示：矩阵含多个版本，frozen 严格检查版本 {current_version}；历史行跳过严格定义检查")
    check_header(header)
    check_rows(rows, args.stage, current_version)
    if args.docs is not None and rows:
        check_dangling(rows, args.docs, args.stage, current_version)

    for message in warnings:
        print(f"WARN  {message}")
    for message in errors:
        print(f"ERROR {message}")

    if errors:
        print(f"\n失败：{len(errors)} 个错误，{len(warnings)} 个警告")
        return 1
    print(f"\n通过：{len(rows)} 行，{len(warnings)} 个警告")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
