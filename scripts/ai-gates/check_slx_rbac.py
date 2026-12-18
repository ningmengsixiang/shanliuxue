#!/usr/bin/env python3
"""I1-02 切片门禁：九角色/35权限点/127授权与 permission_matrix.csv 一致（base/full 同内容）。"""
from pathlib import Path
import csv, re, sys
ROOT = Path(__file__).resolve().parents[2]
CSV = ROOT / 'admin_spec/rbac/permission_matrix.csv'
SQL = [ROOT / 'shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql', ROOT / 'shanliuxue-admin/backend/script/sql/full/ry_vue_5.X.sql']
ROLE_ID = {'超级管理员':1,'运营负责人':101,'内容运营':102,'内容审核员':103,'认证审核员':104,'财务':105,'客服':106,'数据分析':107,'系统管理员':108}
MARK = '-- I1-02 九角色与权限矩阵种子'

def main():
    rows = list(csv.DictReader(CSV.open(encoding='utf-8-sig')))
    roles = list(rows[0].keys())[2:]
    errs = []
    if len(rows) != 35: errs.append(f'matrix rows {len(rows)} != 35')
    if roles != list(ROLE_ID): errs.append(f'matrix role headers {roles}')
    blocks = []
    for f in SQL:
        t = f.read_text(encoding='utf-8')
        if MARK not in t: errs.append(f'{f}: missing I1-02 block'); continue
        block = t[t.index(MARK):]
        blocks.append(block)
        for n in roles:
            if block.count("'"+n+"'") < 1: errs.append(f'{f}: missing role {n}')
        for r in rows:
            if "'"+r['权限码']+"'" not in block: errs.append(f'{f}: missing perm {r["权限码"]}')
        if 'insert into sys_role_menu (role_id,menu_id) values' not in block: errs.append(f'{f}: missing role_menu insert')
        if 'update sys_tenant_package' not in block or not all(str(i) in block for i in range(3000,3036)): errs.append(f'{f}: new permission menus not appended to sys_tenant_package.menu_ids')
        elif True:
            sec = block.split('insert into sys_role_menu (role_id,menu_id) values',1)[1]
            got = set(re.findall(r'\((\d+),\s*(\d+)\)', sec))
            exp = {(str(ROLE_ID[c]), str(3000+i)) for i,r in enumerate(rows,1) for c in roles if r[c] != '—'}
            if got != exp: errs.append(f'{f}: role_menu grants differ: got={len(got)} exp={len(exp)} missing={len(exp-got)} extra={len(got-exp)}')
    if len(blocks)==2 and blocks[0]!=blocks[1]: errs.append('base/full I1-02 block differs')
    if errs: print('FAIL'); print('\n'.join(errs)); return 1
    print(f'PASS: 9 SHLX roles, 35 permission points, {sum(1 for r in rows for c in roles if r[c] != "—")} role_menu grants (base/full identical)')
    return 0
if __name__ == '__main__': sys.exit(main())