#!/usr/bin/env bash
# Runs the same stages as GitHub Actions on your own machine, without Docker.
# Needs: Java 17+, Maven, Node, Python 3 and Google Chrome.
set -euo pipefail
cd "$(dirname "$0")/.."
rm -rf reports app/target ui-tests/target
mkdir -p reports/unit reports/api reports/ui

echo "== 1 Mask data, build, unit tests"
python3 scripts/mask_data.py
(cd app && mvn -q -B package -Dmaven.test.failure.ignore=true > ../reports/build.log 2>&1) || { tail -40 reports/build.log; exit 1; }

if curl -fs http://localhost:8080 > /dev/null; then echo "Port 8080 is already in use. Stop that program first."; exit 1; fi
java -jar app/target/bank-app.jar > reports/app.log 2>&1 &
APP=$!
trap 'kill $APP' EXIT
scripts/wait-for.sh http://localhost:8080/api/health

echo "== 2 API tests"
npx --yes newman@6.2.3 run postman/bank-api.postman_collection.json -e postman/local.postman_environment.json \
  -r cli,junit --reporter-junit-export reports/api/api-results.xml --suppress-exit-code

echo "== 3 UI tests"
(cd ui-tests && mvn -B test -Dmaven.test.failure.ignore=true)
(cd ui-tests && npx --yes allure-commandline@2.46.2 generate target/allure-results --single-file --clean -o target/allure-report)

echo "== 4 Quality gate"
cp app/target/surefire-reports/TEST-*.xml reports/unit/
cp ui-tests/target/surefire-reports/TEST-*.xml reports/ui/
cp -r app/target/site/jacoco reports/coverage
python3 scripts/quality_gate.py reports
