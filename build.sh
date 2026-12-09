#!/bin/sh
# Compiles the application and the tests, runs the tests and builds whist.jar.
# Requires JDK 17 or newer (javac, java, jar on the PATH). No other dependencies.
set -e
cd "$(dirname "$0")"
rm -rf build
mkdir -p build/classes build/test-classes
javac --release 17 -encoding UTF-8 -d build/classes $(find src/main/java -name "*.java")
javac --release 17 -encoding UTF-8 -cp build/classes -d build/test-classes $(find src/test/java -name "*.java")
java -cp build/classes:build/test-classes whist.test.TestRunner
jar --create --file whist.jar --main-class whist.WhistApp -C build/classes .
echo "Built whist.jar - start it with: java -jar whist.jar"
