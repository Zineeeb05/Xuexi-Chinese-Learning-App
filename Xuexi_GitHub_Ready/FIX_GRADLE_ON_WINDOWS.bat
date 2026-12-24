@echo off
setlocal
set PORT=7890

echo =====================================================
echo Xuexi Gradle Fix
echo =====================================================
echo.
echo This will set Gradle proxy to 127.0.0.1:%PORT%
echo If your VPN HTTP port is not %PORT%, close this file and edit PORT above.
echo.
pause

mkdir "%USERPROFILE%\.gradle" 2>nul
(
echo org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
echo systemProp.http.proxyHost=127.0.0.1
echo systemProp.http.proxyPort=%PORT%
echo systemProp.https.proxyHost=127.0.0.1
echo systemProp.https.proxyPort=%PORT%
echo systemProp.http.nonProxyHosts=localhost^|127.0.0.1
echo systemProp.https.nonProxyHosts=localhost^|127.0.0.1
) > "%USERPROFILE%\.gradle\gradle.properties"

echo.
echo Gradle proxy file created here:
echo %USERPROFILE%\.gradle\gradle.properties
echo.
echo Now download gradle-8.9-bin.zip in your browser and put it here:
echo %USERPROFILE%\Downloads\gradle-8.9-bin.zip
echo.
echo Direct link:
echo https://services.gradle.org/distributions/gradle-8.9-bin.zip
echo.
pause
