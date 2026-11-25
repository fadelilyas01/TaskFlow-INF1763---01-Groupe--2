
$ErrorActionPreference = "Stop"

# Issue #29 - Detection automatique des doublons

$projet = Split-Path $PSScriptRoot -Parent
$test = Join-Path $PSScriptRoot "execution-auto-doublons"
$data = Join-Path $test "data"
$bin = Join-Path $test "bin"

New-Item -ItemType Directory -Force $data | Out-Null
New-Item -ItemType Directory -Force $bin | Out-Null

# Preparer un CSV contenant un doublon
$source = Join-Path $PSScriptRoot "donnees\taches_doublons.csv"
$destination = Join-Path $data "taches.csv"

if (-not (Test-Path $source)) {
    throw "ECHEC : fichier de test introuvable"
}

$lignes = @(
    [System.IO.File]::ReadAllLines($source) |
    Where-Object { $_.Trim() -ne "" }
)

$lignes[0] = $lignes[0].TrimStart([char]0xFEFF)

[System.IO.File]::WriteAllLines(
    $destination,
    [string[]]$lignes,
    [System.Text.UTF8Encoding]::new($false)
)

# Compiler Java
$javaFiles = @(
    Get-ChildItem (Join-Path $projet "src") -Filter "*.java" |
    Select-Object -ExpandProperty FullName
)

& javac -encoding UTF-8 -d $bin @javaFiles

if ($LASTEXITCODE -ne 0) {
    throw "ECHEC : compilation Java"
}

# Lancer TaskFlow dans le dossier isole
Push-Location $test

try {
    $ancienMode = $ErrorActionPreference
    $ErrorActionPreference = "Continue"

    try {
        $sortie = & java -cp $bin Main 2>&1 | Out-String
    }
    finally {
        $ErrorActionPreference = $ancienMode
    }
}
finally {
    Pop-Location
}

Write-Host "=== RESULTAT DU TEST ==="
Write-Host $sortie

# Verifier que le doublon est detecte
if (
    $sortie -match "identifiant dupliqu" -and
    $sortie -match "Ligne 3" -and
    $sortie -match "Interruption"
) {
    Write-Host "SUCCES : doublon #1 detecte"
    Write-Host "TEST DES DOUBLONS TERMINE AVEC SUCCES"
}
else {
    throw "ECHEC : doublon non detecte correctement"
}
