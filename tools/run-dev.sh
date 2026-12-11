#!/bin/sh
# Compiles a client from this checkout and runs it with the JVM flags its packaged launchers use.
#
#   tools/run-dev.sh [desktop|mobile] [args...]
#   tools/run-dev.sh desktop puzzle /abs/path/to/test.pzl
#
# Arguments go to the client's main class. It runs with its module folder as the working
# directory, so give file arguments as absolute paths.
#
# A plain `java -cp ... forge.view.Main` crashes at startup on Java 17+: XStream needs the
# --add-opens flags, which the packaged jars carry in their manifest (honoured only by java -jar).
set -e

root=$(cd "$(dirname "$0")/.." && pwd)
client=${1:-desktop}
[ $# -gt 0 ] && shift

case $client in
    desktop) module=forge-gui-desktop;    main=forge.view.Main; props="mandatory.java.args addopen.java.args" ;;
    mobile)  module=forge-gui-mobile-dev; main=forge.app.Main;  props="mandatory.java.args" ;;
    *) echo "Usage: tools/run-dev.sh [desktop|mobile] [args...]" >&2; exit 2 ;;
esac

# Same properties the module's launchers are built from.
flags=""
for p in $props; do
    value=$(sed -n "s:.*<$p>\(.*\)</$p>.*:\1:p" "$root/$module/pom.xml")
    if [ -z "$value" ]; then
        echo "run-dev: <$p> not found in $module/pom.xml" >&2
        exit 1
    fi
    flags="$flags $value"
done

# Building in the reactor makes sibling modules resolve to their target/classes,
# not to older jars in ~/.m2. Each module writes the classpath file; $module is last.
cpfile="$root/$module/target/run-dev.classpath"
cd "$root"
mvn -q -pl "$module" -am compile dependency:build-classpath -Dmdep.outputFile="$cpfile"

cd "$root/$module"
# $flags is split into words on purpose.
# shellcheck disable=SC2086
exec java $flags -cp "target/classes:$(cat "$cpfile")" "$main" "$@"
