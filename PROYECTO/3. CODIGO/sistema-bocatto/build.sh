#!/bin/sh
rm -rf build && mkdir -p build/classes && javac --release 8 -encoding UTF-8 -Xlint:-options -d build/classes $(find src -name '*.java') && cp -r web build/classes/web && printf 'Main-Class: bocatto.BocattoApp\n' > build/manifest.txt && jar cfm bocatto.jar build/manifest.txt -C build/classes . && echo OK
