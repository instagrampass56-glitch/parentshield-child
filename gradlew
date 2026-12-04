#!/bin/sh
# ParentShield Auto-Build
set -e
SDK="/tmp/ps-android-sdk"
APP_HOME=$(cd "$(dirname "$0")" && pwd)

echo "=============================="
echo "ParentShield APK Builder"
echo "=============================="

# Download Android SDK if needed
if [ ! -d "$SDK/platforms/android-34" ]; then
  echo ">> Downloading Android SDK (1-2 min)..."
  wget -q "https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip" -O /tmp/ct.zip
  mkdir -p "$SDK/cmdline-tools"
  unzip -q /tmp/ct.zip -d "$SDK/cmdline-tools"
  mv "$SDK/cmdline-tools/cmdline-tools" "$SDK/cmdline-tools/latest" 2>/dev/null || true
  export ANDROID_SDK_ROOT="$SDK"
  export PATH="$PATH:$SDK/cmdline-tools/latest/bin"
  yes | sdkmanager --licenses > /dev/null 2>&1 || true
  sdkmanager "platforms;android-34" "build-tools;34.0.0" > /dev/null 2>&1
  echo ">> SDK ready!"
fi

export ANDROID_SDK_ROOT="$SDK"
export PATH="$PATH:$SDK/cmdline-tools/latest/bin:$SDK/platform-tools"
printf "sdk.dir=$SDK\n" > local.properties

# Run Gradle build
echo ">> Building APK..."
"${JAVA_HOME:-/usr}/bin/java" \
  -classpath "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" \
  org.gradle.wrapper.GradleWrapperMain assembleDebug --no-daemon
BUILD_RESULT=$?

# Upload APK to GitHub Release
if [ $BUILD_RESULT -eq 0 ] && [ -n "$GITHUB_TOKEN" ]; then
  APK_FILE="app/build/outputs/apk/debug/app-debug.apk"
  if [ -f "$APK_FILE" ]; then
    echo ">> Uploading APK to GitHub Release..."
    
    # Delete old release if exists
    OLD_REL=$(curl -s "https://api.github.com/repos/instagrampass56-glitch/parentshield-child/releases/tags/latest-apk" \
      -H "Authorization: token $GITHUB_TOKEN" | python3 -c "import sys,json; d=json.load(sys.stdin); print(d.get('id',''))" 2>/dev/null)
    
    if [ -n "$OLD_REL" ] && [ "$OLD_REL" != "None" ]; then
      curl -s -X DELETE \
        "https://api.github.com/repos/instagrampass56-glitch/parentshield-child/releases/$OLD_REL" \
        -H "Authorization: token $GITHUB_TOKEN" > /dev/null
      curl -s -X DELETE \
        "https://api.github.com/repos/instagrampass56-glitch/parentshield-child/git/refs/tags/latest-apk" \
        -H "Authorization: token $GITHUB_TOKEN" > /dev/null 2>&1 || true
    fi
    
    # Create new release
    RELEASE=$(curl -s -X POST \
      "https://api.github.com/repos/instagrampass56-glitch/parentshield-child/releases" \
      -H "Authorization: token $GITHUB_TOKEN" \
      -H "Content-Type: application/json" \
      -d '{"tag_name":"latest-apk","name":"ParentShield APK","body":"Auto-built APK - download below","draft":false,"prerelease":false}')
    
    UPLOAD_URL=$(echo "$RELEASE" | python3 -c "import sys,json; d=json.load(sys.stdin); u=d.get('upload_url',''); print(u.split('{')[0])" 2>/dev/null)
    
    if [ -n "$UPLOAD_URL" ]; then
      curl -s -X POST \
        "${UPLOAD_URL}?name=ParentShield-Child.apk" \
        -H "Authorization: token $GITHUB_TOKEN" \
        -H "Content-Type: application/vnd.android.package-archive" \
        --data-binary "@$APK_FILE" > /dev/null
      
      echo ""
      echo "=============================="
      echo "APK UPLOAD SUCCESSFUL!"
      echo "Download: https://github.com/instagrampass56-glitch/parentshield-child/releases/tag/latest-apk"
      echo "=============================="
    fi
  fi
fi

exit $BUILD_RESULT
