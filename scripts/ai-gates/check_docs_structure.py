#!/usr/bin/env python3
"""文档结构门禁：frontmatter、冻结状态、相对链接、feature 头、统计。"""
from pathlib import Path
import re, sys

ROOT = Path(__file__).resolve().parents[2]
DOCS = ROOT / 'docs'
WORK_TYPES = {'PROFILE','PACKAGE','STANDARDS','INV','GAP','MIG','IDREG','SELFCHECK','READINESS','DIFF','CLAR','CR','FREEZE','EVD','API-FIELDS','DATA-DDL','QA'}
REQUIRED = ['project_id','doc_id','doc_type','spec_version','status','owner','updated_at','changelog']

def main():
    errors = []
    md = list(DOCS.rglob('*.md'))
    frozen = 0; work = 0
    for p in md:
        rel = p.relative_to(ROOT)
        t = p.read_text(encoding='utf-8')
        if p.name == 'README.md' or not t.startswith('---\n'):
            continue
        end = t.find('\n---\n', 4)
        if end < 0: errors.append(f'{rel}: frontmatter 未闭合'); continue
        fm = t[4:end]
        for k in REQUIRED:
            if not re.search(rf'^{k}:', fm, re.M): errors.append(f'{rel}: 缺 {k}')
        dt = (re.search(r'^doc_type: (.+)$', fm, re.M) or [None,''])[1].strip()
        sv = (re.search(r'^spec_version: (.+)$', fm, re.M) or [None,''])[1].strip()
        st = (re.search(r'^status: (.+)$', fm, re.M) or [None,''])[1].strip()
        if dt not in WORK_TYPES:
            frozen += 1
            if st != '已冻结': errors.append(f'{rel}: 基线文档 status={st} 非 已冻结')
            # 2026-12-23 起基线文档允许经 CR 批准后升版（semver）；版本号与 CR 记录的一致性由 CR-REG-001 与 READINESS 治理
            if not re.match(r'^\d+\.\d+\.\d+$', sv): errors.append(f'{rel}: 基线文档 spec_version={sv} 非 X.Y.Z')
        else:
            work += 1
    # links (all md + root docs)
    for p in list(md) + [ROOT/'README.md', ROOT/'AGENTS.md']:
        if not p.exists(): continue
        t = p.read_text(encoding='utf-8')
        for m in re.finditer(r'\]\(([^)#]+)(?:#[^)]*)?\)', t):
            tgt = m.group(1).strip()
            if tgt.startswith(('http','mailto:','#')): continue
            q = (p.parent / tgt).resolve()
            if not q.exists(): errors.append(f'{p.relative_to(ROOT)}: 断链 {tgt}')
    # feature headers
    feats = list(DOCS.rglob('*.feature')); tagsc=set(); sc=0
    for p in feats:
        t=p.read_text(encoding='utf-8')
        for k in ['doc_id','spec_version','status','language']:
            if f'# {k}:' not in t: errors.append(f'{p.relative_to(ROOT)}: feature 缺 {k}')
        if '# status: 已冻结' not in t: errors.append(f'{p.relative_to(ROOT)}: feature 未冻结')
        m_sv = re.search(r'^# spec_version:\s*(\S+)', t, re.M)
        if m_sv and not re.match(r'^\d+\.\d+\.\d+$', m_sv.group(1)): errors.append(f'{p.relative_to(ROOT)}: feature spec_version 非 X.Y.Z')
        tags = [x for x in re.findall(r'@sc-(\d{3})\b', t)]
        for x in tags:
            if x in tagsc: errors.append(f'duplicate SC tag {x}')
            tagsc.add(x)
        sc += len(re.findall(r'^\s*Scenario(?: Outline)?:', t, re.M))
    print(f'md={len(md)} baseline_frozen_docs={frozen} work_docs={work} features={len(feats)} scenarios={sc} SCtags={len(tagsc)}')
    if errors:
        print('FAIL'); print('\n'.join('  - '+e for e in errors[:80])); return 1
    print('PASS: frontmatter / frozen status / links / feature headers')
    return 0

if __name__ == '__main__':
    sys.exit(main())