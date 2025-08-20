#!/bin/bash

SDIR=$(dirname $(readlink -f ${BASH_SOURCE[0]}))

IMAGE=cr.jaegertracing.io/jaegertracing/jaeger:2.9.0

# podman run --rm --interactive --tty \
#     --mount type=bind,src=$SDIR,dst=/conf \
#     --publish 4317:4317 \
#     --publish 4318:4318 \
#     $IMAGE \
#         --config file:/conf/config.yaml

podman run --rm --interactive --tty \
    --publish 14317:4317 \
    --publish 14318:4318 \
    $IMAGE \
