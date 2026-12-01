#!/bin/bash

cd "$(dirname "$0")" || exit 1

set -a
source .env || exit 1
set +a

exec ./mvnw spring-boot:run