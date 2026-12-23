#!/usr/bin/env python3
"""SLX RBAC 1.2.0 门禁（A3/A4/A5，2026-12-23 用户批准 CR）。

校验 base/full 同一 RBAC 种子块：
- 9 个 SHLX 角色，canonical role_key（A3）与 biz_data_scope（A5）；
- 131 个 F 权限点：API-001 非空 x-permission（1.2.0 起 131 个，已含 A4 导出拆分 sys:export:apply；1.1.0 为 130 + 拆分新增 apply）取并集 {sys:export:apply}；
  perms 集合精确相等；M/C 候选菜单 parent 正确；
- sys_role_menu 授权集合与 PERMISSION-MAP-001.csv final_grant 完全一致（381 行）；
- 只读角色（数据分析）不得持有写码，仅允许自助导出申请/报表导出；
- 租户套餐逐 id 同步；base/full 块字节一致。

旧 I1-02 的 35 功能点/127 授权语义已按 A4 展开与只读替换，由 final_* 记录承接。
"""
from pathlib import Path
import csv, re, sys, collections

ROOT = Path(__file__).resolve().parents[2]
SQLS = [ROOT/'shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql',
        ROOT/'shanliuxue-admin/backend/script/sql/full/ry_vue_5.X.sql']
MAP_CSV = ROOT/'docs/00-governance/PERMISSION-MAP-001.csv'
API_YAML = ROOT/'docs/02-design/API-001.yaml'
MARK = '-- SLX RBAC 1.2.0'

# A3 canonical role_key；A5 biz_data_scope
ROLES = {
    1:   ('超级管理员', 'superadmin',          'ALL'),
    101: ('运营负责人', 'operation_lead',      'ALL'),
    102: ('内容运营',   'content_operator',    'CONTENT'),
    103: ('内容审核员', 'content_auditor',     'COMMUNITY'),
    104: ('认证审核员', 'certification_auditor','CERT'),
    105: ('财务',       'finance',             'FINANCE'),
    106: ('客服',       'customer_service',    'ASSIGNED'),
    107: ('数据分析',   'data_analyst',        'ALL_READONLY'),
    108: ('系统管理员', 'system_admin',        'SYSTEM'),
}
ANALYST_WRITE_ALLOW = {'sys:export:apply', 'analytics:export'}  # 自助申请/脱敏报表导出
EXPORT_APPLY = 'sys:export:apply'

def load_api_codes():
    """从 API-001.yaml 静态抽取非空 x-permission（不引入 PyYAML 硬依赖：用正则兜底）。"""
    text = API_YAML.read_text(encoding='utf-8')
    return {v for v in re.findall(r'x-permission:\s*([A-Za-z0-9_:.\-]+)', text) if v != 'null'}

def parse_block(sql_text):
    i = sql_text.index(MARK)
    return sql_text[i:]

def parse_menus(block):
    """返回 f_perms: {menu_id: perms}; f_parent; mc: {id:(type,parent)}。"""
    f_perms, f_parent, mc = {}, {}, {}
    # 逐行解析菜单 VALUES 元组（生成器保证单行一条）
    for ln in block.splitlines():
        m = re.match(r"\((\d+),\s*'((?:[^']|'')*)',\s*(\d+),.*?, '([MCF])', '[01]', '[01]', '([^']*)',", ln)
        if not m:
            continue
        mid, _name, parent, mtype, perms = m.groups()
        mid, parent = int(mid), int(parent)
        mc[mid] = (mtype, parent)
        if mtype == 'F':
            f_perms[mid] = perms
            f_parent[mid] = parent
    return f_perms, f_parent, mc

def parse_roles(block):
    """role_id -> (role_key, biz_scope)，取角色 upsert 元组。"""
    out = {}
    # 仅在角色 INSERT 段（sys_role 到菜单 DELETE 之间）解析
    seg = block.split('DELETE FROM sys_role_menu')[0]
    for ln in seg.splitlines():
        m = re.match(r"\((\d+), '000000', '[^']*', '([a-z_]+)', .*?, 1, '([A-Z_]+)'\),?$", ln)
        if m:
            rid, key, scope = int(m.group(1)), m.group(2), m.group(3)
            out[rid] = (key, scope)
    # role_id=1 由 UPDATE 置 ALL
    if re.search(r"UPDATE sys_role SET is_builtin=1, biz_data_scope='ALL' WHERE role_id=1", block):
        out[1] = ('superadmin', 'ALL')
    return out

def parse_grants(block):
    """role_id -> set(menu_id)，取末尾 sys_role_menu 段。"""
    i = block.rfind('INSERT INTO sys_role_menu (role_id,menu_id) VALUES')
    seg = block[i:]
    pairs = set()
    for rid, mid in re.findall(r'\((\d+),\s*(\d+)\)', seg):
        pairs.add((int(rid), int(mid)))
    return pairs

def main():
    errs = []
    api_codes = load_api_codes()
    if len(api_codes) not in (130, 131):
        errs.append(f'API-001 非空 x-permission 数={len(api_codes)}，期望 130（API-001 1.1.0）或 131（1.2.0 起含 sys:export:apply）')
    if len(api_codes) == 131 and EXPORT_APPLY not in api_codes:
        errs.append('API-001 非空 x-permission 数=131 但缺少 sys:export:apply')
    expected_perms = set(api_codes) | {EXPORT_APPLY}

    # CSV 期望矩阵
    rows = list(csv.DictReader(MAP_CSV.open(encoding='utf-8-sig')))
    final_perm = {r['api_perm_code'] for r in rows if r['record_type'] == 'final_perm'}
    final_grant = collections.defaultdict(set)
    for r in rows:
        if r['record_type'] == 'final_grant':
            final_grant[int(r['role_id'])].add(r['api_perm_code'])
    if len(final_perm) != 131 or final_perm != expected_perms:
        errs.append(f'CSV final_perm 与规则集合不一致：csv={len(final_perm)} expected={len(expected_perms)} '
                     f'缺={sorted(expected_perms-final_perm)} 多={sorted(final_perm-expected_perms)}')
    if sum(len(v) for v in final_grant.values()) != 381:
        errs.append(f'CSV final_grant 总行数={sum(len(v) for v in final_grant.values())}，期望 381')

    blocks = {}
    for f in SQLS:
        if not f.exists():
            errs.append(f'{f} 不存在'); continue
        t = f.read_text(encoding='utf-8')
        if MARK not in t:
            errs.append(f'{f}: 缺少 {MARK} 种子块'); continue
        blocks[f.name] = parse_block(t)
        b = blocks[f.name]

        f_perms, f_parent, mc = parse_menus(b)
        # F 点集合
        if set(f_perms.values()) != expected_perms:
            errs.append(f'{f.name}: F perms 集合不等（F行数={len(f_perms)}） '
                        f'缺={sorted(expected_perms-set(f_perms.values()))} '
                        f'多={sorted(set(f_perms.values())-expected_perms)}')
        if len(f_perms) != 131:
            errs.append(f'{f.name}: F 点数={len(f_perms)}，期望 131')
        # M/C 数量与 parent
        n_m = sum(1 for t_,_ in mc.values() if t_=='M')
        n_c = sum(1 for t_,_ in mc.values() if t_=='C')
        if (n_m, n_c) != (10, 55):
            errs.append(f'{f.name}: M/C 数={n_m}/{n_c}，期望 10/55')
        for mid, p in f_parent.items():
            if p not in mc or mc[p][0] != 'C':
                errs.append(f'{f.name}: F {mid} parent {p} 不是 C 菜单')
        # 角色
        roles = parse_roles(b)
        for rid, (name, key, scope) in ROLES.items():
            if rid not in roles:
                errs.append(f'{f.name}: 缺角色 {rid}')
            elif roles[rid] != (key, scope):
                errs.append(f'{f.name}: 角色 {rid}={roles[rid]}，期望 ({key},{scope})')
        # 授权：menu_id -> perm 反查
        mid2perm = {mid: p for mid, p in f_perms.items()}
        got_pairs = parse_grants(b)
        got_by_role = collections.defaultdict(set)
        for rid, mid in got_pairs:
            if mid in mid2perm:
                got_by_role[rid].add(mid2perm[mid])
        for rid in ROLES:
            exp = final_grant.get(rid, set())
            if got_by_role.get(rid, set()) != exp:
                errs.append(f'{f.name}: 角色 {rid} 授权不一致 缺={sorted(exp-got_by_role.get(rid,set()))[:8]} '
                            f'多={sorted(got_by_role.get(rid,set())-exp)[:8]} '
                            f'(got {len(got_by_role.get(rid,set()))} / exp {len(exp)})')
        # 只读不变式：107 不得持写码（白名单除外）
        write_like = set()
        for c in expected_perms:
            # 写码判定：非 GET 且非 view；sys:export:view 拆分后为只读
            if c.endswith(':view') or c in ('dashboard:view',):
                continue
            if c in ANALYST_WRITE_ALLOW:
                continue
            # 其余动作码（edit/update/review/approve/handle/moderate/publish/ship/adjust/grant/export/import/status/recheck/feature）均为写
            write_like.add(c)
        bad = got_by_role.get(107, set()) & write_like
        if bad:
            errs.append(f'{f.name}: 数据分析(107) 持有写码 {sorted(bad)}')
        # 套餐同步：每个菜单 id 都应有 FIND_IN_SET 守卫
        for mid in list(mc.keys()):
            if f"FIND_IN_SET('{mid}', menu_ids)" not in b:
                errs.append(f'{f.name}: 租户套餐缺少菜单 {mid} 同步')

    # base/full 块字节一致
    if len(blocks) == 2 and blocks[list(blocks)[0]] != blocks[list(blocks)[1]]:
        errs.append('base/full RBAC 1.2.0 块不一致')

    if errs:
        print('FAIL:')
        for e in errs:
            print(' -', e)
        return 1

    counts = {rid: len(final_grant[rid]) for rid in ROLES}
    print('PASS: 9 roles canonical+scope, 131 F perms (API ∪ export:apply), '
          '10 M/55 C menus, 381 role_menu grants '
          f'({", ".join(f"{ROLES[r][1]}={counts[r]}" for r in ROLES)}), '
          'analyst readonly invariant, tenant package, base/full identical')
    return 0

if __name__ == '__main__':
    sys.exit(main())
