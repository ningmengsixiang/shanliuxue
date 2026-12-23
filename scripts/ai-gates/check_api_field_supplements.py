#!/usr/bin/env python3
"""校验 API 字段级补充文档及 API-001 指针：全覆盖，x-api-id 唯一，CSV 映射一致。

期望 operation 数以 API-001.yaml 实际解析结果（info.x-api-id-count 与 paths）为准，
不再硬编码历史基线 282；新增/删除 op 时同步更新 info.x-field-contracts 与 FIELD-MAP。
"""
from pathlib import Path
import csv, re, sys
import yaml
ROOT = Path(__file__).resolve().parents[2]
API = ROOT / 'docs/02-design/API-001.yaml'
SUPP = sorted((ROOT/'docs/02-design').glob('API-001-FIELDS-*.md'))
MAP = ROOT / 'docs/02-design/API-001-FIELD-MAP.csv'

def main():
    api = yaml.safe_load(API.read_text(encoding='utf-8'))
    errs=[]; seen={}; doc_by_api={}
    ops={o['x-api-id']: (m.upper(),p,o) for p,i in api['paths'].items() for m,o in i.items() if isinstance(o,dict) and 'x-api-id' in o}
    for f in SUPP:
        t = f.read_text(encoding='utf-8')
        hs = re.findall(r'^###\s+\d+\.\d+\s+`?(API-[A-Z0-9-]+)`?', t, re.M)
        if not hs: errs.append(f'{f.name}: no operation headings found')
        for x in hs:
            if x not in ops: errs.append(f'{f.name}: unknown x-api-id {x}')
            if x in seen: errs.append(f'{f.name}: duplicate {x}')
            seen[x]=f.stem; doc_by_api[x]=f.stem
        if '请求' not in t or '响应' not in t: errs.append(f'{f.name}: missing request/response field sections')
    expected = len(ops)
    declared_count = api.get('info',{}).get('x-api-id-count')
    if declared_count is not None and declared_count != expected:
        errs.append(f'info.x-api-id-count={declared_count} != actual ops {expected}')
    missing = set(ops) - set(seen)
    if missing: errs.append(f'missing field-level schema for {len(missing)} operations: {sorted(missing)[:20]}')
    fc=api.get('info',{}).get('x-field-contracts') or {}
    if fc.get('coverage')!=expected: errs.append(f'x-field-contracts.coverage={fc.get("coverage")} != {expected}')
    if fc.get('total')!=expected: errs.append(f'x-field-contracts.total={fc.get("total")} != {expected}')
    for x,(m,p,o) in ops.items():
        d=o.get('x-field-contract-doc')
        if d != doc_by_api.get(x): errs.append(f'{x}: x-field-contract-doc={d} != {doc_by_api.get(x)}')
        if o.get('x-schema-status') != '已补充（见 x-field-contract-doc）': errs.append(f'{x}: x-schema-status={o.get("x-schema-status")}')
    hp=api.get('info',{}).get('x-header-policy') or {}
    if not hp.get('idempotency'): errs.append('missing info.x-header-policy.idempotency')
    for x,(m,p,o) in ops.items():
        if m in ('POST','PUT','PATCH','DELETE') and not x.startswith('API-AUTH-'):
            if 'X-Idempotency-Key' not in (o.get('x-required-headers') or []): errs.append(f'{x}: missing x-required-headers X-Idempotency-Key')
    if MAP.exists():
        rows=list(csv.DictReader(MAP.open(encoding='utf-8')))
        mm={r['api_id']:r for r in rows}
        if len(rows)!=expected or set(mm)!=set(ops): errs.append(f'FIELD-MAP rows {len(rows)} != {expected} or mismatch')
        for x,r in mm.items():
            if r['field_doc_id']!=doc_by_api.get(x): errs.append(f'FIELD-MAP {x}: doc mismatch')
            if r['method']!=ops[x][0] or r['path']!=ops[x][1]: errs.append(f'FIELD-MAP {x}: method/path mismatch')
    else: errs.append('missing API-001-FIELD-MAP.csv')
    if errs: print('FAIL'); print('\n'.join(errs[:30])); return 1
    print(f'PASS: {len(seen)} API-001 operations covered by field-level supplements ({len(seen)}/{len(ops)}), pointers + FIELD-MAP verified')
    return 0
if __name__ == '__main__': sys.exit(main())