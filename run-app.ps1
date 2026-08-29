# run-app.ps1
$MavenVersion = "3.9.6"
$MavenDir = Join-Path $PSScriptRoot "maven"
$MavenBin = Join-Path $MavenDir "apache-maven-$MavenVersion\bin\mvn.cmd"

if (!(Test-Path $MavenBin)) {
    Write-Host "Local Maven not found. Downloading Apache Maven $MavenVersion..." -ForegroundColor Yellow
    $ZipPath = Join-Path $PSScriptRoot "maven.zip"
    $Url = "https://archive.apache.org/dist/maven/maven-3/$MavenVersion/binaries/apache-maven-$MavenVersion-bin.zip"
    
    try {
        Invoke-WebRequest -Uri $Url -OutFile $ZipPath
        Write-Host "Extracting Maven..." -ForegroundColor Yellow
        Expand-Archive -Path $ZipPath -DestinationPath $MavenDir -Force
        Remove-Item $ZipPath
        Write-Host "Maven installed successfully in local workspace." -ForegroundColor Green
    } catch {
        Write-Error "Failed to set up local Maven automatically: $_"
        exit 1
    }
}

Write-Host "Compiling and starting SkillBridge application..." -ForegroundColor Green
& $MavenBin spring-boot:run
