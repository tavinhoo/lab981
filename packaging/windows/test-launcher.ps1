#Requires -Version 7.2
param([Parameter(Mandatory)][string]$Image, [string]$Launcher = 'Lab 981')
$ErrorActionPreference = 'Stop'
$exe = (Resolve-Path "$Image/$Launcher.exe").Path
foreach ($file in 'runtime/bin/server/jvm.dll','runtime/bin/javafx/glass.dll','runtime/bin/javafx/prism_sw.dll',
        'runtime/legal/java.base/LICENSE','runtime/legal/javafx.graphics/LICENSE','app/LICENSE.txt','app/lab981.jar') {
    if (!(Test-Path "$Image/$file")) { throw "Missing $file" }
}
$start = [Diagnostics.ProcessStartInfo]::new($exe)
$start.WorkingDirectory = $env:TEMP
$start.UseShellExecute = $false
foreach ($key in 'JAVA_HOME','JDK_HOME','MAVEN_HOME','M2_HOME','CLASSPATH','JAVA_TOOL_OPTIONS','_JAVA_OPTIONS','JDK_JAVA_OPTIONS','LAB981_LOCALE') {
    $start.Environment.Remove($key) | Out-Null
}
$start.Environment['PATH'] = "$env:SystemRoot\System32;$env:SystemRoot"
$existing = @(Get-Process -Name $Launcher -ErrorAction SilentlyContinue | ForEach-Object Id)
$app = [Diagnostics.Process]::Start($start)
$window = $null
try {
    $deadline = [DateTime]::UtcNow.AddSeconds(45)
    do {
        Start-Sleep -Milliseconds 400
        $app.Refresh()
        if ($app.HasExited) { throw "Launcher exited: $($app.ExitCode)" }
        # jpackage can spawn a second process for the actual JVM window.
        $window = Get-Process -Name $Launcher -ErrorAction SilentlyContinue |
            Where-Object { $_.Id -notin $existing -and $_.Path -eq $exe -and $_.MainWindowTitle -eq 'Lab 981' } |
            Select-Object -First 1
        if ($window -and $window.Responding) {
            $loaded = @($window.Modules | ForEach-Object FileName)
            foreach ($native in 'bin/server/jvm.dll','bin/javafx/glass.dll') {
                $expected = (Resolve-Path "$Image/runtime/$native").Path
                if ($expected -notin $loaded) { throw "Expected bundled library not loaded: $expected" }
            }
            Write-Host "Responsive desktop window: $exe"
            return
        }
    } while ([DateTime]::UtcNow -lt $deadline)
    throw 'No responsive Lab 981 window within 45 seconds.'
} finally {
    if ($window -and !$window.HasExited) { $window.CloseMainWindow() | Out-Null }
    if (!$app.HasExited) {
        if (!$app.WaitForExit(5000)) { $app.Kill(); throw 'Launcher did not close normally.' }
    }
    $app.Dispose()
}
