#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
echo '== matrix (draft structural) =='
python3 docs/03-quality/check_matrix.py docs/03-quality/MATRIX.csv --docs docs --stage frozen --version 1.0.0
echo '== coverage docs =='
python3 docs/03-quality/check_coverage.py --stage docs
echo '== docs structure =='
python3 scripts/ai-gates/check_docs_structure.py
echo '== I1-01 system config seeds =='
python3 scripts/ai-gates/check_slx_config.py
echo '== I1-02 RBAC seeds =='
python3 scripts/ai-gates/check_slx_rbac.py
echo '== API field supplements =='
python3 scripts/ai-gates/check_api_field_supplements.py
echo '== openapi =='
python3 scripts/ai-gates/check_openapi.py
echo 'ALL DOC GATES PASS'