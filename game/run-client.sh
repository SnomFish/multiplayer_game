#!/usr/bin/env bash

set -euo pipefail

mvn -q validate
mvn -q test-compile

mvn -q compile exec:java -Dexec.mainClass="github.snomfish.client.Client"