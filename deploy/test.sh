#!/bin/sh
set -eu
cd "$(dirname "$0")/.."

export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export PATH="$JAVA_HOME/bin:$PATH"

mvn -f services/user-service/pom.xml test
mvn -f services/clinical-service/pom.xml test
mvn -f services/message-service/pom.xml test
mvn -f search-service/pom.xml test
npm test --prefix image-service
