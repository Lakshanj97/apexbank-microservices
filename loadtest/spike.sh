#!/usr/bin/env bash
# Simulates the salary-day spike against the ALB so ECS service auto scaling adds tasks.
# Run from the lab EC2 instance:  sudo dnf install -y httpd-tools && bash spike.sh <alb-dns-name>
set -euo pipefail
ALB="${1:?usage: spike.sh <alb-dns-name>}"
DURATION="${2:-420}"      # seconds (7 minutes: target tracking needs ~3 minutes of high load)
echo "Baseline (1 request):"; curl -s "http://$ALB/actuator/health"; echo
echo "Spike: 60 concurrent clients for ${DURATION}s on GET /api/loans ..."
ab -q -t "$DURATION" -n 100000000 -c 60 "http://$ALB/api/loans?customerId=cust-001" | grep -E "Complete requests|Failed requests|Requests per second|Time per request|99%"
