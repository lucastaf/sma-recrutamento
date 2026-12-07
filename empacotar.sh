#!/usr/bin/env bash
# Gera sma-recrutamento.zip sem artefatos de build nem segredos (.env).
set -euo pipefail
cd "$(dirname "$0")"
rm -f sma-recrutamento.zip
zip -rq sma-recrutamento.zip . \
  -x '.git/*' 'api/target/*' 'web/node_modules/*' 'web/dist/*' '*/.env' '.env' '.idea/*' '.vscode/*' 'sma-recrutamento.zip'
echo "Gerado: $(pwd)/sma-recrutamento.zip"
