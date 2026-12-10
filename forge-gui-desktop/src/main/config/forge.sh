#!/bin/sh
cd "$(dirname "$0")" || exit 1
java $mandatory.java.args$ -jar $project.build.finalName$ "$@"
