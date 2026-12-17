#!/usr/bin/env python3
"""OpenAPI 门禁：验证 API-001/002 合规范、x-api-id 唯一、索引回链有效。需 pyyaml + openapi-spec-validator。"""
from pathlib import Path
import csv, sys
ROOT = Path(__file__).resolve().parents[2]
def main():
    try:
        import yaml
        from openapi_spec_validator import validate
    except Exception as e:
        print('missing validator deps:', e); return 2
    errors=[]
    for f in ['docs/02-design/API-001.yaml','docs/02-design/API-002-app.yaml']:
        d=yaml.safe_load((ROOT/f).read_text(encoding='utf-8')); validate(d)
        ids=[]; ops=0
        for p,item in d.get('paths',{}).items():
            for m,op in item.items():
                if m in ('get','post','put','delete','patch','head','options','trace'):
                    ops+=1; ids.append(op.get('x-api-id'))
                    if not op.get('x-api-id'): errors.append(f'{f}: {m} {p} 无 x-api-id')
        if len(ids)!=len(set(ids)): errors.append(f'{f}: x-api-id 不唯一')
        print(f'{f}: openapi={d["openapi"]} paths={len(d["paths"])} ops={ops} unique_xapiid={len(set(ids))}')
    for idx, spec in [('docs/02-design/API-INDEX-001.csv','docs/02-design/API-001.yaml'),('docs/02-design/API-INDEX-002.csv','docs/02-design/API-002-app.yaml')]:
        d=yaml.safe_load((ROOT/spec).read_text(encoding='utf-8'))
        known={op.get('x-api-id') for item in d['paths'].values() for m,op in item.items() if m in ('get','post','put','delete','patch')}
        rows=list(csv.DictReader((ROOT/idx).open(encoding='utf-8-sig')))
        miss=[r.get('api_id','') for r in rows if r.get('api_id','') not in known]
        if miss: errors.append(f'{idx}: api_id 不存在 {miss[:5]}')
        print(f'{idx}: rows={len(rows)} missing_refs={len(miss)}')
    if errors:
        print('FAIL\n'+'\n'.join(errors[:50])); return 1
    print('PASS: OpenAPI valid + x-api-id + index refs'); return 0
if __name__ == '__main__': sys.exit(main())
