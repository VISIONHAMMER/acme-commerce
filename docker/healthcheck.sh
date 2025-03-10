#!/usr/bin/env bash
# Container health check: asks Spring Boot Actuator for the service status.
# Uses bash's /dev/tcp so the runtime image does not need curl or wget.
set -euo pipefail

exec 3<>"/dev/tcp/127.0.0.1/${SERVER_PORT:-8080}"
printf 'GET /actuator/health HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n' >&3
grep -q '"status":"UP"' <&3
