### 结构

### Docker 部署

Jenkins 需要 Java 21、SSH、SCP 和 tar；NAS 需要 Docker 和 Docker Compose。Jenkins 源码管理先检出最新代码，构建脚本无需在 NAS 上执行 `git pull` 或 Gradle。

在 Jenkins 的“执行 Shell”构建步骤中调用项目的构建脚本：

```bash
bash build.sh
```

完整部署逻辑直接配置在 Jenkins 的 Shell 构建步骤中，不额外维护部署脚本文件。先在 Jenkins 工作区执行 `build.sh`，由 Gradle Wrapper 打包，将 JAR、依赖、默认配置和 `start.sh` 写入 `./app`。然后打包传到 NAS 暂存目录，通过 SSH 在 NAS 执行校验、停止旧容器和文件替换。

SSH 配置为 `root@172.17.0.1`、密钥 `/var/jenkins_home/keys/id_rsa`，部署目录为 `/vol1/1000/docker/Chowh-Bot-Shiro`。需要调整时，修改 Jenkins Shell 中的对应变量。

NAS 的文件替换顺序：

1. 删除旧 `app/lib` 和 `app/config`，复制 Jenkins 生成的新目录、JAR 和启动脚本。
2. 在 NAS 上判断 `/vol1/1000/docker/Chowh-Bot-Shiro/config/` 是否存在，存在时将全部内容（含隐藏文件）覆盖到 NAS 的 `app/config/`。
3. 在 NAS 上判断 `/vol1/1000/docker/Chowh-Bot-Shiro/lib/` 是否存在，存在时将全部内容覆盖到 NAS 的 `app/lib/`。
4. 更新 Dockerfile、Compose 和 `.dockerignore`，在 NAS 构建镜像。

因此，环境文件应维护在 NAS 根目录的 `config/.env.<profile>` 中；只放在旧 `app/config` 中的文件会被清除。数据库、媒体等不在 `app/lib`、`app/config` 内的文件会保留。覆盖操作遇到同名文件时，以 NAS 根目录中的文件为准。

当前保留启动命令为注释，脚本完成后容器不会自动启动。需要启动时，在 NAS 项目根目录执行：

```bash
docker compose up -d --no-build --force-recreate chowh-bot-shiro
```

Compose 将 `./app` 挂载到容器的 `/app`，通过 `/bin/bash /app/start.sh` 启动。默认 profile 为 `dev`；使用生产环境时，在 Compose 的 `environment` 中设置 `SPRING_PROFILES_ACTIVE=prod`。

如果只需要本地构建产物，执行 `bash build.sh` 即可。Dockerfile 从 `app/lib/` 读取依赖来安装匹配版本的 Playwright 浏览器，Jenkins 无需运行 Docker。

### MCP 客户端

MCP 客户端默认关闭。连接 Streamable HTTP 服务时，在 `config/.env.dev`（或当前 profile 对应的 `.env` 文件）中设置以下变量，然后重启应用。

```dotenv
BOT_MCP_ENABLED=true
BOT_MCP_URL=https://chowhound.5ddd.com:9900
BOT_MCP_ENDPOINT=/mcp
BOT_MCP_API_KEY=填写完整的密钥
```

`BOT_MCP_URL` 填写服务的协议、主机和端口，`BOT_MCP_ENDPOINT` 填写以 `/` 开头的 MCP 路径。客户端通过 `X-API-Key` 请求头发送 `BOT_MCP_API_KEY`。启用后，应用会在启动时初始化同步客户端，请求超时为 20 秒。

如果访问 MCP 服务需要 HTTP 代理，在对应的 `.env` 中设置 `BOT_MCP_USE_PROXY=true`，并填写 `BOT_PROXY_HOST` 和 `BOT_PROXY_PORT`。
