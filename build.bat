@echo off
REM Compiles the application and the tests, runs the tests and builds whist.jar.
REM Requires JDK 17 or newer on the PATH. Run from the project folder.
cd /d "%~dp0"
if exist build rmdir /s /q build
mkdir build\classes build\test-classes
dir /s /b src\main\java\*.java > build\main-sources.txt
dir /s /b src\test\java\*.java > build\test-sources.txt
javac --release 17 -encoding UTF-8 -d build\classes @build\main-sources.txt || exit /b 1
javac --release 17 -encoding UTF-8 -cp build\classes -d build\test-classes @build\test-sources.txt || exit /b 1
java -cp build\classes;build\test-classes whist.test.TestRunner || exit /b 1
jar --create --file whist.jar --main-class whist.WhistApp -C build\classes . || exit /b 1
echo Built whist.jar - start it with: java -jar whist.jar
