# scripts/ai-gates（0.1.0 首个门禁切片）

本轮新增：
- `run_all.sh`：运行文档侧全部门禁（矩阵结构 frozen 版本 1.0.0 → coverage docs → 结构 → OpenAPI）。
- `check_docs_structure.py`：frontmatter、冻结状态 1.0.0、链接、feature 头与 SC 标签唯一。
- `check_openapi.py`：OpenAPI 规范验证（需 pyyaml + openapi-spec-validator）、x-api-id 唯一、API-INDEX 回链。
- `check_slx_config.py`：I1-01 的 12 个系统参数种子 base/full 一致。
- `check_slx_rbac.py`：I1-02 的 9 个内置角色 / 35 个权限点 / 127 条授权与 permission_matrix.csv 一致，base/full 同块。
- `check_api_field_supplements.py`：API-001 字段级契约增补文件覆盖的 x-api-id 必须存在、不重复，并报告覆盖数。

未实现（仍为 GAP-001-10/25）：真实产品测试、E2E、`check_residual`/`check_sql_parity`/`check_secrets`/sensitive UI、CI 中后端编译。