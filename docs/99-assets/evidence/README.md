# 验收证据目录（evidence）

> 已登记 `EVD-001`（TC-089）、`EVD-002`（TC-087）、`EVD-003`（TC-046）；此 README 仍规定存放与命名。不得把文档自查/自述当作产品验收证据。

## 命名

- `EVD-001-<说明>.png` / `EVD-001-<说明>.json` / `EVD-001-<说明>.md`
- EVD ID 与 `MATRIX.csv.evd_id` 一一对应；EVD 可从矩阵和 TC 双向查到。

## 最小字段

```yaml
evd_id: EVD-001
tc_id: TC-001
sc_id: SC-001
spec_version: 0.1.0
commit: <sha>
environment: <env / browser / API base>
executed_at: 2026-12-17T10:00:00+08:00
executor: <agent or name>
steps: "<可重放命令/操作>"
expected: "<预期>"
actual: "<实际>"
result: 通过 / 失败
artifacts: ["...png", "...log"]
```

## 规则

- 失败证据同样保留；不得补拍、伪造或修改。
- UI 需关键状态截图（含空/加载/错误）；API 需请求/响应/测试报告；数据需查询与结果。
- 不得包含真实个人敏感信息；测试数据须虚构并脱敏。
- 记录环境、commit、命令/步骤，确保他人可重放。