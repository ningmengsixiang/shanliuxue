---
name: start-acceptance
description: 启动 shanliuxue-admin（后端 8085 / 前端 5778）供用户验收：服务检查、后端构建、前端 dev、就绪探针、浏览器冒烟。当用户要求启动项目、验收、看效果、冒烟页面时使用。
---

# 启动验收

## 进程保活（强制）

后端与前端 dev 都是常驻进程，一律 detached 启动：

```bash
(cd <目录> && nohup <启动命令> > /tmp/<日志名>.log 2>&1 < /dev/null &)
```

禁止用 Bash `run_in_background` 启动常驻服务（会被超时回收）。启动后用 `pgrep -fl "ruoyi-admin.jar|vite"` 与端口探针确认存活；验收结束后按端口停进程。

## 流程

1. 服务检查：

   ```bash
   /opt/homebrew/opt/mysql@8.0/bin/mysql -h127.0.0.1 -uroot -proot -e "select 1"
   redis-cli --no-auth-warning -a ruoyi123 -n 2 ping
   ```

2. 后端构建（缺少 jar 或源码有改动时）：

   ```bash
   cd backend && mvn -q package -DskipTests
   ```

3. detached 启动后端（端口 8085）：

   ```bash
   (cd backend && nohup java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8085 > /tmp/shanliuxue-admin-backend.log 2>&1 < /dev/null &)
   ```

4. detached 启动前端（node_modules 缺失先 `pnpm install`）：

   ```bash
   (cd frontend && VITE_API_TARGET=http://localhost:8085 nohup pnpm -F base-web dev > /tmp/shanliuxue-admin-frontend.log 2>&1 < /dev/null &)
   ```

5. 就绪探针：
   - 后端：`curl -s http://localhost:8085/auth/code` 返回含 `captchaEnabled` / `img`；
   - 前端：`curl -s -o /dev/null -w "%{http_code}" http://localhost:5778/` 返回 200。

6. 浏览器冒烟（若任务选择 AI 自测）：Playwright headless 用本机 Chrome，打开 `http://localhost:5778`，先 `waitForSelector('input', { timeout: 90000 })`（Vite 首次编译较慢），截图并 Read 查看：页面标题与品牌应为闪留学运营管理端，含租户号输入框。临时截图与脚本用完删除。

7. 报告：给用户 URL 与账号——`http://localhost:5778`，租户号 `000000`，`admin / admin123`（验证码按需从 Redis 读取或临时关闭并恢复）。

## 停止服务

按端口定位 PID 后 SIGTERM，先停前端再停后端：

```bash
for port in 5778 8085; do
  pid=$(lsof -tnP -iTCP:$port -sTCP:LISTEN); [ -n "$pid" ] && kill $pid
done
```

## 验证码处理

优先不关闭验证码：`GET /auth/code` 返回 `uuid`，答案在 Redis db2 键 `global:captcha_codes:<uuid>`。

确需临时关闭时，重启后端追加 `--captcha.enable=false`；任务结束必须去掉该参数重启恢复并清理缓存。