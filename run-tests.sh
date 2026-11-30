#!/usr/bin/env bash
# 一键运行全部单元测试（41 项）。在项目根目录执行：bash run-tests.sh
set -e
cd "$(dirname "$0")"

OUT="out/test-classes"
mkdir -p "$OUT"

javac -encoding UTF-8 -d "$OUT" $(find src -name "*.java" | sort)
javac -encoding UTF-8 -cp "$OUT" -d "$OUT" $(find test -name "*.java" | sort)

echo "=== ScientificCalcTest ==="
java -cp "$OUT" ScientificCalcTest
echo "=== InverseFuncTest ==="
java -cp "$OUT" InverseFuncTest
echo "=== EqualsPlanATest ==="
java -cp "$OUT" EqualsPlanATest
echo "=== ALL TESTS PASSED ==="
