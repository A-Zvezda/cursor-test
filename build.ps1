$ErrorActionPreference = "Stop"
$env:JAVA_HOME = "C:\Users\paht\.jdks\ms-17.0.18"

$projectDir = $PSScriptRoot
$wrapperJar = Join-Path $projectDir ".mvn\wrapper\maven-wrapper.jar"
$wrapperProps = Join-Path $projectDir ".mvn\wrapper\maven-wrapper.properties"

if (-not (Test-Path $wrapperJar)) {
    $wrapperUrl = (Get-Content $wrapperProps | Where-Object { $_ -match "^wrapperUrl=" }) -replace "wrapperUrl=", ""
    Write-Host "Downloading Maven Wrapper..."
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest -Uri $wrapperUrl -OutFile $wrapperJar -UseBasicParsing
}

$javaExe = Join-Path $env:JAVA_HOME "bin\java.exe"
& $javaExe -classpath $wrapperJar "-Dmaven.multiModuleProjectDirectory=$projectDir" org.apache.maven.wrapper.MavenWrapperMain @args
