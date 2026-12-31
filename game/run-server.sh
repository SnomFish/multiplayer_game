#!/usr/bin/env bash

set -euo pipefail

mvn -q compile exec:java -Dexec.mainClass="github.snomfish.ServerMain"