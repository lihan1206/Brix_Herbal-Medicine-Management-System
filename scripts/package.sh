#!/usr/bin/env bash
set -euo pipefail

# 轻量打包：剔除 node_modules、venv、target、dist、.git、测试用例/脚本等无关文件
# 生成 medicine-management-release.tar.gz 于项目根目录

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUTPUT="$ROOT_DIR/medicine-management-release.tar.gz"

cd "$ROOT_DIR"

tar -czf "$OUTPUT" \
  --exclude='.git' \
  --exclude='*.log' \
  --exclude='node_modules' \
  --exclude='dist' \
  --exclude='target' \
  --exclude='build' \
  --exclude='venv' \
  --exclude='.venv' \
  --exclude='__pycache__' \
  --exclude='.pytest_cache' \
  --exclude='coverage' \
  --exclude='.nyc_output' \
  --exclude='.idea' \
  --exclude='.vscode' \
  --exclude='**/__tests__' \
  --exclude='**/tests' \
  --exclude='**/*.spec.*' \
  --exclude='**/*.test.*' \
  --exclude='**/jest.config.*' \
  --exclude='**/vitest.config.*' \
  --exclude='**/karma.conf.*' \
  --exclude='**/mocha.*' \
  --exclude='**/*.py' \
  --exclude='**/*.pyc' \
  --exclude='**/tmp' \
  --exclude='**/temp' \
  --exclude='**/.DS_Store' \
  --exclude='**/Thumbs.db' \
  \
  README.md \
  docker-compose.yml \
  sql \
  frontend \
  backend

SIZE=$( (stat -f%z "$OUTPUT" 2>/dev/null) || (stat -c%s "$OUTPUT" 2>/dev/null) || echo 0 )
echo "打包完成: $OUTPUT ($(printf '%0.2f' "$(echo "$SIZE / 1048576" | bc -l)") MB)"
