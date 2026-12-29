---
project_id: shanliuxue
doc_id: EVD-020
doc_type: EVIDENCE
spec_version: 1.0.0
status: 已冻结
owner: lead (AI)
updated_at: 2026-12-29
changelog:
  - 1.0.0 | 2026-12-29 | 新增上线阻塞项 1/2 的 E2E 证据：H5 49 路由接真实 /app/** 后端 + 管理端 base-web 业务页接 /shlx/** 后端；含构建、Mock 回归、真实数据 E2E 与浏览器渲染证据
---

# EVD-020 — H5 与管理端前端接入真实 API 闭环

- **日期**：2026-12-29
- **执行人**：lead (AI)
- **环境**：macOS 本机；后端 `http://127.0.0.1:8086`（ruoyi-admin）；MySQL 8 `127.0.0.1:3306/shanliuxue_admin`；Redis db2；Chrome Headless CDP
- **对应切片**：QA-REPORT-001 §4 上线阻塞项 1（H5 49 路由 Mock → `/app/**`）与 2（管理端 Vben 业务页 → `/shlx/**`）

## 1. H5 真实 API 接入

实现：
- 新增 `shanliuxue-h5/js/api.js`：真实 API 客户端（默认 `http://127.0.0.1:8086`，支持 `?api=` / `window.SLX_API_BASE` 覆盖；`clientid`、Bearer Token、`/app/auth/sms-login`、`/app/auth/sms-codes`、401 清理）。
- 新增 `shanliuxue-h5/js/api-bridge.js`：真实登录（验证码/密码）→ `/app/me/summary`、院校/专业/案例/招生项目/名师/讲座/帖子/排名/消息/订单/收藏/选校/老师端数据并行水合至 `SLX_DATA`；收藏（`/app/me/collections`）、选校（`/app/me/school-list`）、社区点赞（`/app/community/posts/{id}/reaction`）改走真实 API；`?mock=1` 可保留纯本地 Mock 模式。
- `shanliuxue-h5/js/assets.js`：118 个素材由远程托管 URL 改为本地 `assets/*`（远程链接会过期/偶发失败导致破图）；`build.py` 同步复制 `assets/` 到 `dist/assets/`，产物可离线本地打开。
- `shanliuxue-h5/tools/e2e-real.js`：真实后端 E2E（登录→水合→收藏/选校/点赞往返→49 路由真实数据渲染）。
- `shanliuxue-h5/tools/smoke.js`：默认 `?mock=1` 保留原型交互回归。

命令与结果：
- `python3 shanliuxue-h5/build.py` → built `dist/index.html` + `dist/assets/` PASS
- `node shanliuxue-h5/tools/e2e-real.js` → **9/9 断言 PASS**（`REAL E2E PASS`，JS 异常 0，49 路由无空页/undefined/NaN/破图）｜日志 `EVD-020-h5-real-e2e.log`
- `node shanliuxue-h5/tools/smoke.js` → **106 项通过 / 0 失败**（49 路由 + 全站交互链路）｜日志 `EVD-020-h5-mock-smoke.log`
- 实测：真实短信登录 13800000002/123456 → `#/identity` 且持有 token；水合 4 所院校、4 个专业、2 位名师、2 个案例、2 个招生项目、2 篇帖子、1 场讲座；收藏/选校/点赞均落库后可撤回。

证据文件：`EVD-020-h5-real-e2e.js`、`EVD-020-h5-real-e2e.log`、`EVD-020-h5-mock-smoke.log`。

## 2. 管理端 Vben `apps/base-web` 业务页接入 `/shlx/**`

实现：
- `src/api/shlx-admin.ts`：`/shlx/**` 请求封装与列表归一化（`rows`/`total`/`data.items`）。
- `src/views/shlx/`：`DashboardPage.vue`（`/shlx/dashboard/overview|todos|funnel` + `/shlx/analytics/overview`）、`OpsPage.vue` + `config.ts`（内容运营、用户与预约、社区审核、交易与财务、平台配置 5 个域共 30 个 Tab，覆盖院校/专业/案例/招生项目/学分项目/榜单/录取率测试/用户/预约/线索/帖子/评论/院校讨论/敏感词/举报/申诉/订单/商品/售后/汇款/收款账户/优惠券/积分/AI/翻译/功能开关/搜索/关于）；社区审核 Tab 提供「通过/下架」真实调用 `POST /shlx/{posts|comments|discussions}/{id}/moderate`，下架填写原因码并携带 `expectedReviewStatus` 防并发覆盖。
- `src/router/routes/static/shlx.ts`：6 个运营页面路由（`/shlx/dashboard|content|users|community|trade|platform`）。
- `src/preferences.ts`：`accessMode` 由 `backend` 改为 `mixed`，确保不依赖后端菜单种子也能挂载静态业务路由。
- 修复 Vben 5.7 + zod 4 生产构建登录表单崩溃：`packages/@core/ui-kit/form-ui/src/{form-render/form-field.vue,form-render/form.vue,use-form-context.ts}` 对 Zod schema 做 `toRaw`，避免 Vue reactive proxy 触发 `_zod` 只读属性不变量错误（修复前登录页 inputs 为空，无法登录）。

命令与结果：
- `pnpm exec vue-tsc --noEmit --skipLibCheck` → 0 error
- `pnpm build` → exit 0（3.13s，生成 `dist/` 与 `dist.zip`）｜日志 `EVD-020-admin-build.log`
- 本地反向代理 `/api` → `127.0.0.1:8086`（`EVD-020-admin-preview-proxy.py`），Chrome Headless 真实管理员登录（admin / admin123 + 图形验证码）→ 逐页访问 6 个业务页：
  - `/shlx/dashboard`：真实指标卡（今日新增用户 3、今日预约 9、待办 0）与漏斗/分析数据；
  - `/shlx/content`：表内可见哥伦比亚大学、香港大学等 4 所真实院校；
  - `/shlx/users`：可见林同学 `138****0002`、积分 120、实名 approved；
  - `/shlx/community`：可见真实帖子「悉尼大学和墨尔本大学怎么选」；
  - `/shlx/trade`：真实表头与空态（种子无订单）；
  - `/shlx/platform`：可见协议版本 1.0 / privacy_policy 等真实记录。
- **6/6 路由渲染 PASS，JS 异常 0**｜日志 `EVD-020-admin-ui-e2e.log`

证据文件：`EVD-020-admin-ui-e2e.js`、`EVD-020-admin-ui-e2e.log`、`EVD-020-admin-preview-proxy.py`、`EVD-020-admin-build.log`。

## 3. 结论与边界

- 上线阻塞项 1（H5 Mock → 真实 `/app/**`）与 2（管理端业务页 → `/shlx/**`）已完成前后端联调与自动化 E2E，非仅页面占位。
- **不改 `MATRIX.csv`**（仍 通过 3 / 未执行 191），不宣称整体验收通过；三端原生工程、第三方适配器真实接入、生产发布配置仍为后续项。
