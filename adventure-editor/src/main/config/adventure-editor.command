#!/bin/sh
cd "$(dirname "$0")" || exit 1
java -Xmx4096m -Dfile.encoding=UTF-8 -jar $project.build.finalName$ "$@"
