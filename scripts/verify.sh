#!/usr/bin/env bash
# Step 3: checks which profile and database each running container is using.
# Usage: ./scripts/verify.sh            (checks dev on :8080 and prod on :8081 if they are running)
check() {
  local name="$1" url="$2"
  echo "---- $name ($url) ----"
  if body=$(curl -fsS "$url/api/info" 2>/dev/null); then
    echo "$body"
  else
    echo "not reachable (is it running?)"
  fi
  echo
}
check "DEV  (expect profile dev,  database H2)"    http://localhost:8080
check "PROD (expect profile prod, database MySQL)" http://localhost:8081
