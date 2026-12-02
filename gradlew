#!/bin/sh
set -e
APP_HOME=$(dirname "$0")
exec "${JAVA_HOME:-/usr}/bin/java" -classpath "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
