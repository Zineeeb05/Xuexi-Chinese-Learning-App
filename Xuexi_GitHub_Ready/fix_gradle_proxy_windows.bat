@echo off
mkdir "%USERPROFILE%\.gradle" 2>nul
(
echo systemProp.http.proxyHost=127.0.0.1
echo systemProp.http.proxyPort=7890
echo systemProp.https.proxyHost=127.0.0.1
echo systemProp.https.proxyPort=7890
echo systemProp.http.nonProxyHosts=localhost^|127.0.0.1
echo systemProp.https.nonProxyHosts=localhost^|127.0.0.1
) > "%USERPROFILE%\.gradle\gradle.properties"
echo Done. If your VPN port is not 7890, edit %USERPROFILE%\.gradle\gradle.properties manually.
pause
