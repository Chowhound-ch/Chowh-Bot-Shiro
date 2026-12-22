#!/bin/bash

set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")"

command -v java >/dev/null

# 在宿主机使用 Java 21 和项目自带的 Gradle Wrapper 打包。
sh ./gradlew --no-daemon bootJar
test -f ./build/libs/Chowh-Bot-Shiro-0.0.1.jar
test -d ./build/libs/lib
test -d ./build/libs/config

if ! compgen -G './build/libs/lib/playwright-*.jar' > /dev/null; then
    echo '缺少 build/libs/lib/playwright-*.jar，构建产物不完整。' >&2
    exit 1
fi
printf '使用宿主机构建产物：%s/build/libs/lib\n' "$PWD"

# 在 Jenkins 工作区生成完整产物；环境配置在 NAS 部署时覆盖。
test ! -L ./app
mkdir -p ./app
rm -rf -- ./app/lib ./app/config
cp -f ./build/libs/Chowh-Bot-Shiro-0.0.1.jar ./app/
cp -a ./build/libs/lib ./app/lib
cp -a ./build/libs/config ./app/config
sed 's/\r$//' ./start.sh > ./app/start.sh
chmod +x ./app/start.sh

echo '构建完成：./app'
