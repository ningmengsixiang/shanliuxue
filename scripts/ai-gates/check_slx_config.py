#!/usr/bin/env python3
"""I1-01 切片门禁：校验闪留学系统参数种子在 base/full 同时存在。"""
from pathlib import Path
import re, sys
ROOT=Path(__file__).resolve().parents[2]
KEYS=['appointment_response_hours','appointment_escalate_hours','order_pay_timeout_minutes','order_auto_confirm_days','order_auto_review_days','push_daily_limit','login_fail_lock_count','login_fail_lock_minutes','export_max_rows','remittance_recheck_threshold','remittance_review_sla_workdays','ai_daily_cost_alert']
def main():
    errs=[]
    for f in ['shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql','shanliuxue-admin/backend/script/sql/full/ry_vue_5.X.sql']:
        t=(ROOT/f).read_text(encoding='utf-8')
        for k in KEYS:
            n=len(re.findall(r"sys_config values\([^\n]*'"+re.escape(k)+"'", t))
            if n!=1: errs.append(f'{f}: {k} 出现 {n} 次（应 1）')
    if errs: print('FAIL'); print('\n'.join(errs)); return 1
    print(f'PASS: {len(KEYS)} SHLX sys_config seeds in base/full'); return 0
if __name__=='__main__': sys.exit(main())
