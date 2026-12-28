#!/bin/sh
echo "Downloading gradle wrapper..."
mkdir -p ~/.gradle/wrapper/dists
if [ ! -f gradle/wrapper/gradle-wrapper.jar ]; then
  curl -sSL -o gradle/wrapper/gradle-wrapper.jar https://raw.githubusercontent.com/gradle/gradle/v8.2.0/gradle/wrapper/gradle-wrapper.jar
fi
exec java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain "$@"
