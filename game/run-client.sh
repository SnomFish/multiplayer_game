#!/usr/bin/env bash

set -euo pipefail
cd "$(dirname "$0")"
mvn -q -pl protocol,client -am test-compile
exec java -cp "protocol/target/classes:client/target/classes" github.snomfish.game.client.Client "$@"