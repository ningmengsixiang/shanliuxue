#!/usr/bin/env python3
"""全量覆盖审计（补充 check_matrix.py 只检查矩阵内行的问题）。
用法: python3 docs/03-quality/check_coverage.py [--stage docs|accept]
  docs  : 文档覆盖是否齐全（REQ/NFR 全覆盖、核心场景、SC/TC 一致、结构一致）
  accept: 在 docs 基础上还要求所有行已执行、有 EVD；REQ 行有 api_id（NFR 行不要求）
退出码 0=通过；1=有缺口。"""
from pathlib import Path
import argparse, csv, re, sys
from collections import Counter

HERE = Path(__file__).resolve().parent
DOCS = HERE.parent

def ids(pattern, text):
    return sorted(set(re.findall(pattern, text, re.M)))

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--stage', choices=('docs', 'accept'), default='docs')
    args = ap.parse_args()
    p1 = (DOCS / '01-requirements' / 'PRD-001-app.md').read_text(encoding='utf-8')
    p2 = (DOCS / '01-requirements' / 'PRD-002-admin.md').read_text(encoding='utf-8')
    all_reqs = ids(r'^\| (REQ-ADM-\d{3})（', p2) + ids(r'^\| (REQ-APP-\d{3}) \|', p1)
    all_nfrs = ids(r'^\| (NFR-\d{3}) \|', p2) + ids(r'^\| (NFR-APP-\d{3}) \|', p1)
    features = sorted(DOCS.rglob('*.feature'))
    sc_tags = set(); scenario_count = 0; feature_files = [p for p in features if '/bdd' in str(p)]
    for p in feature_files:
        t = p.read_text(encoding='utf-8')
        scenario_count += len(re.findall(r'^\s*Scenario(?: Outline)?:', t, re.M))
        sc_tags.update('SC-' + n for n in re.findall(r'@sc-(\d{3})\b', t))
    with (HERE / 'MATRIX.csv').open(encoding='utf-8-sig', newline='') as f:
        rows = list(csv.DictReader(f))
    covered = {r['req_id'] for r in rows if r['req_id'].startswith('REQ-')}
    missing_reqs = sorted(set(all_reqs) - covered)
    extra = sorted(covered - set(all_reqs))
    covered_nfrs = {r['req_id'] for r in rows if r['req_id'].startswith('NFR-')}
    missing_nfrs = sorted(set(all_nfrs) - covered_nfrs)
    sc_ids = {r['sc_id'] for r in rows if r['sc_id']}
    missing_sc_in_matrix = sorted(sc_tags - sc_ids)
    missing_sc_in_features = sorted(sc_ids - sc_tags)
    core_by_req = {r['req_id'] for r in rows if r['core'] == '是'}
    no_core = sorted((set(all_reqs) & covered) - core_by_req)
    results = Counter(r['result'] for r in rows)
    no_evd = sum(1 for r in rows if not r.get('evd_id'))
    no_api = sum(1 for r in rows if not r.get('api_id'))
    req_no_api = sum(1 for r in rows if r['req_id'].startswith('REQ-') and not r.get('api_id'))
    print(f'全部 REQ: {len(all_reqs)}（ADM {len([x for x in all_reqs if x.startswith("REQ-ADM")])} + APP {len([x for x in all_reqs if x.startswith("REQ-APP")])}）；矩阵覆盖 REQ: {len(covered & set(all_reqs))}；缺: {len(missing_reqs)}')
    print(f'全部 NFR: {len(all_nfrs)}；矩阵覆盖 NFR: {len(covered_nfrs)}；缺: {len(missing_nfrs)}')
    print(f'feature files: {len(feature_files)}；SC tags: {len(sc_tags)}；scenarios: {scenario_count}；矩阵 SC: {len(sc_ids)}')
    print(f'矩阵行: {len(rows)}；result={dict(results)}；没有 evd_id 的行: {no_evd}；没有 api_id 的行: {no_api}')
    print(f'缺核心行的 REQ: {len(no_core)}')
    if missing_reqs: print('MISSING REQ:', ', '.join(missing_reqs))
    if missing_nfrs: print('MISSING NFR:', ', '.join(missing_nfrs))
    if extra: print('EXTRA REQ:', ', '.join(extra))
    if missing_sc_in_matrix: print('SC in feature not matrix:', ', '.join(missing_sc_in_matrix))
    if missing_sc_in_features: print('SC in matrix not feature:', ', '.join(missing_sc_in_features))
    if no_core: print('NO CORE:', ', '.join(no_core))
    errors = []
    if missing_reqs: errors.append(f'{len(missing_reqs)} 条 REQ 无 BDD/矩阵覆盖')
    if missing_nfrs: errors.append(f'{len(missing_nfrs)} 条 NFR 无 TC/矩阵覆盖')
    if missing_sc_in_matrix or missing_sc_in_features: errors.append('SC 标签/矩阵不一致')
    if no_core: errors.append(f'{len(no_core)} 条 REQ 无 core=是')
    if extra: errors.append(f'{len(extra)} 条矩阵 REQ 不在 PRD')
    if args.stage == 'accept':
        if results.get('未执行', 0): errors.append(f"{results['未执行']} 行为未执行")
        if no_evd: errors.append(f'{no_evd} 行无 evd_id')
        if req_no_api: errors.append(f'{req_no_api} 条 REQ 行无 api_id')
        if results.get('失败', 0): errors.append(f"{results['失败']} 行失败")
    if args.stage == 'docs' and req_no_api:
        print(f'WARN: {req_no_api} 条 REQ 行尚无 api_id（接口契约尚未绑定；文档阶段不阻断覆盖判定）')
    if errors:
        print('FAIL(' + args.stage + '): ' + '；'.join(errors))
        return 1
    print('PASS(' + args.stage + '): 全量 REQ/NFR 覆盖、核心标记、SC/TC 一致性通过')
    return 0

if __name__ == '__main__':
    sys.exit(main())