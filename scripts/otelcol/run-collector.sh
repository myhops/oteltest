#!/bin/bash

SDIR=$(dirname $(readlink -f ${BASH_SOURCE[0]}))

IMAGE=ghcr.io/open-telemetry/opentelemetry-collector-releases/opentelemetry-collector-contrib:0.132.0

podman run --rm --interactive --tty \
    --mount type=bind,src=$SDIR,dst=/conf \
    --publish 4317:4317 \
    --publish 4318:4318 \
    $IMAGE \
        --config file:/conf/config.yaml