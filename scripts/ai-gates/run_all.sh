#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
echo '== matrix (draft structural) =='
python3 docs/03-quality/check_matrix.py docs/03-quality/MATRIX.csv --docs docs --stage frozen --version 1.0.0
echo '== coverage docs =='
python3 docs/03-quality/check_coverage.py --stage docs
echo '== docs structure =='
python3 scripts/ai-gates/check_docs_structure.py
echo '== openapi =='
python3 scripts/ai-gates/check_openapi.py
echo 'ALL DOC GATES PASS'
