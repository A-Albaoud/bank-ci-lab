#!/usr/bin/env bash
# Waits up to 90 seconds for a URL to answer. Usage: wait-for.sh URL
for _ in $(seq 1 45); do
  curl -fs "$1" > /dev/null && { echo "Ready: $1"; exit 0; }
  sleep 2
done
echo "Gave up waiting for $1"
exit 1
