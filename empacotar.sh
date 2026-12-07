#!/usr/bin/env bash
# Gera sma-recrutamento.zip com o código-fonte, sem arquivos gerados nem dados locais.
set -euo pipefail
cd "$(dirname "$0")"

ZIP=sma-recrutamento.zip
NOME=sma-recrutamento
rm -f "$ZIP"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
mkdir "$TMP/$NOME"

rsync -a \
  --exclude target/ \
  --exclude data/ \
  --exclude .idea/ \
  --exclude .vscode/ \
  --exclude .git/ \
  --exclude frontend/node_modules/ \
  --exclude frontend/node/ \
  --exclude frontend/dist/ \
  --exclude "$ZIP" \
  --exclude .env \
  ./ "$TMP/$NOME/"

(cd "$TMP" && zip -qr "$OLDPWD/$ZIP" "$NOME")
echo "Gerado $ZIP ($(du -h "$ZIP" | cut -f1))"
