#!/usr/bin/env bash

set -euo pipefail
cd "$(dirname "$0")"
mvn -q -pl protocol,server -am test-compile
exec java -cp "protocol/target/classes:server/target/classes" github.snomfish.game.server.Server
