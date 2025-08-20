#!/bin/bash

SDIR=$(dirname $(readlink -f ${BASH_SOURCE[0]}))

(
    cd $SDIR/../..
    mvn install

    export OTEL_SDK_DISABLED="false"
    export OTEL_SERVICE_NAME="otel test java app"
    export LOGGING_LEVEL_ROOT="debug" # info is default
    java -javaagent:./opentelemetry-javaagent.jar  -jar target/oteltest-0.0.1-SNAPSHOT.jar
)

