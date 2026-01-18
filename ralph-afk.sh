#!/bin/bash
set -e

if [ -z "$1" ]; then
  echo "Usage: $0 <iterations>"
  exit 1
fi

for ((i=1; i<=$1; i++)); do
  result=$(docker sandbox run claude --permission-mode acceptEdits -p "@PRD.json @progress.txt \
1. Read the PRD and progress files. \
2. Find the high priority incomplete task and implement it. \
3. YOU choose which task is highest priority. \
4. Create tests to test functionality and run them. \
5. Commit your changes if all tests pass. \
6. Update progress.txt with what you did if tests pass. \
7. Update PRD.json by marking passes to true for the completed task. \
ONLY DO ONE TASK AT A TIME. \
  If the PRD is complete, output <promise>COMPLETE</promise>.")

  echo "$result"

  if [[ "$result" == *"<promise>COMPLETE</promise>"* ]]; then
    echo "PRD complete after $i iterations."
    exit 0
  fi
done