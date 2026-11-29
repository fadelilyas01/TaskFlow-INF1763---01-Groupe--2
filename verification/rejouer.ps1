
param(
    [switch]$GenererReferences,
    [switch]$Version100Confirmee
)

$ErrorActionPreference = "Stop"

$racine = Split-Path -Parent $PSScriptRoot
$dossierScenarios = Join-Path $PSScriptRoot "scenarios"
$dossierReferences = Join-Path $PSScriptRoot "references"

$utf8 = New-Object System.Text.UTF8Encoding($false)
$dossierTemp = Join-Path ([System.IO.Path]::GetTempPath()) (
    "TaskFlow-US29-" + [guid]::NewGuid().ToString("N")
)
$dossierClasses = Join-Path $dossierTemp "classes"

New-Item -ItemType Directory -Force $dossierClasses |
    Out-Null

if ($GenererReferences -and -not $Version100Confirmee) {
    throw "Confirmer le commit v1.0.0 avant de generer les references."
}

try {
    Write-Host "=== Filet de securite TaskFlow - US-29 ==="

    if ($GenererReferences) {
        $dossierSources = Join-Path $PSScriptRoot "reference-v1.0.0"
        if (-not (Test-Path $dossierSources)) {
            $dossierSources = Join-Path $racine "src"
        }
        Write-Host "Version de reference : v1.0.0"
        $sources = @(Get-ChildItem $dossierSources -Filter "*.java" -Recurse |
            ForEach-Object { $_.FullName })
        if ($sources.Count -eq 0) {
            throw "Aucun fichier Java trouve dans les sources de reference."
        }
        & javac -encoding UTF-8 -d $dossierClasses $sources
        if ($LASTEXITCODE -ne 0) {
            throw "Echec de la compilation Java de reference."
        }
        $classpath = $dossierClasses
    }
    else {
        Write-Host "Version actuelle de TaskFlow"
        Push-Location $racine
        try {
            & (Join-Path $racine "mvnw.cmd") -q compile dependency:copy-dependencies
            if ($LASTEXITCODE -ne 0) {
                throw "Echec de la compilation Maven ou de la copie des dependances."
            }
        }
        finally {
            Pop-Location
        }
        $dossierClasses = Join-Path $racine "target\classes"
        $classpath = $dossierClasses + ";" + (Join-Path $racine "target\dependency\*")
    }

    Write-Host "Compilation reussie."

    $scenarios = @(
        Get-ChildItem $dossierScenarios -Filter "*.in" |
            Sort-Object Name
    )

    if ($scenarios.Count -lt 6) {
        throw "Il faut au moins 6 scenarios .in."
    }

    if ($GenererReferences) {
        New-Item -ItemType Directory -Force $dossierReferences |
            Out-Null
    }

    $reussis = 0
    $echecs = 0

    foreach ($scenario in $scenarios) {

        Write-Host ""
        Write-Host "Test : $($scenario.Name)"

        # Un repertoire isole pour chaque scenario
        $dossierTest = Join-Path $dossierTemp $scenario.BaseName

        New-Item -ItemType Directory -Force $dossierTest |
            Out-Null

        $classePrincipale = if (Test-Path (Join-Path $dossierClasses "ca\inf1763\taskflow\Main.class")) { "ca.inf1763.taskflow.Main" } else { "Main" }

        $processInfo = New-Object System.Diagnostics.ProcessStartInfo
        $processInfo.FileName = "java"
        $processInfo.Arguments = (
            '-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "' +
            $classpath + '" ' + $classePrincipale
        )

        $processInfo.WorkingDirectory = $dossierTest
        $processInfo.UseShellExecute = $false
        $processInfo.RedirectStandardInput = $true
        $processInfo.RedirectStandardOutput = $true
        $processInfo.RedirectStandardError = $true
        $processInfo.StandardOutputEncoding = $utf8
        $processInfo.StandardErrorEncoding = $utf8
        $processInfo.CreateNoWindow = $true

        $processus = New-Object System.Diagnostics.Process
        $processus.StartInfo = $processInfo

        try {
            [void]$processus.Start()

            $entrees = [System.IO.File]::ReadAllText(
                $scenario.FullName,
                $utf8
            )

            $processus.StandardInput.Write($entrees)
            $processus.StandardInput.Close()

            $sortie = $processus.StandardOutput.ReadToEnd()
            $erreur = $processus.StandardError.ReadToEnd()

            $processus.WaitForExit()
            $codeRetour = $processus.ExitCode
        }
        finally {
            $processus.Dispose()
        }

        if ($codeRetour -ne 0 -or $erreur.Length -gt 0) {
            Write-Host "ECHEC : erreur d'execution." -ForegroundColor Red
            Write-Host $erreur
            $echecs++
            continue
        }

        $cheminReference = Join-Path $dossierReferences (
            $scenario.BaseName + ".out"
        )

        if ($GenererReferences) {
            [System.IO.File]::WriteAllText(
                $cheminReference,
                $sortie,
                $utf8
            )

            Write-Host "Reference creee : $cheminReference"
            $reussis++
        }
        elseif (Test-Path $cheminReference) {
            $attendu = [System.IO.File]::ReadAllText(
                $cheminReference,
                $utf8
            )

            # Normalisation des fins de ligne pour robustesse multi-plateformes (CRLF / LF)
            $attenduNormalise = ($attendu -replace "\r\n", "`n").TrimEnd()
            $sortieNormalise = ($sortie -replace "\r\n", "`n").TrimEnd()

            if ([string]::Equals(
                $attenduNormalise,
                $sortieNormalise,
                [System.StringComparison]::Ordinal
            )) {
                Write-Host "REUSSI : sorties identiques." -ForegroundColor Green
                $reussis++
            }
            else {
                Write-Host "ECHEC : sorties differentes." -ForegroundColor Red

                Compare-Object `
                    ($attenduNormalise -split "`n") `
                    ($sortieNormalise -split "`n") |
                    Out-String | Write-Host

                $echecs++
            }
        }
        else {
            Write-Host "REFERENCE ABSENTE : $cheminReference" -ForegroundColor Yellow
            Write-Host "Execution obtenue, mais comparaison impossible."
            $echecs++
        }
    }

    Write-Host ""
    Write-Host "=== BILAN ==="
    Write-Host "Reussis : $reussis"
    Write-Host "Echecs : $echecs"

    if ($echecs -gt 0) {
        exit 1
    }
}
finally {
    if (Test-Path $dossierTemp) {
        Remove-Item $dossierTemp -Recurse -Force
    }
}
