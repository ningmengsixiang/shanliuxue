#!/usr/bin/env python3
"""校验 API 字段级补充文档：覆盖的 x-api-id 存在且不重复，并报告覆盖数。"""
from pathlib import Path
import re, sys
import yaml
ROOT = Path(__file__).resolve().parents[2]
API = ROOT / 'docs/02-design/API-001.yaml'
SUPP = sorted((ROOT/'docs/02-design').glob('API-001-FIELDS-*.md'))

def main():
    api = yaml.safe_load(API.read_text(encoding='utf-8'))
    ids = {o['x-api-id'] for i in api['paths'].values() for o in i.values() if isinstance(o,dict) and 'x-api-id' in o}
    seen = set(); errs = []
    for f in SUPP:
        t = f.read_text(encoding='utf-8')
        hs = re.findall(r'^###\s+\d+\.\d+\s+`?(API-[A-Z0-9-]+)`?', t, re.M)
        if not hs: errs.append(f'{f.name}: no operation headings found')
        for x in hs:
            if x not in ids: errs.append(f'{f.name}: unknown x-api-id {x}')
            if x in seen: errs.append(f'{f.name}: duplicate {x}')
            seen.add(x)
        if '请求' not in t or '响应' not in t: errs.append(f'{f.name}: missing request/response field sections')
    missing = ids - seen
    if missing: errs.append(f'missing field-level schema for {len(missing)} operations: {sorted(missing)[:20]}')
    if errs: print('FAIL'); print('\n'.join(errs)); return 1
    print(f'PASS: {len(seen)} API-001 operations covered by field-level supplements ({len(seen)}/{len(ids)})')
    return 0
if __name__ == '__main__': sys.exit(main())