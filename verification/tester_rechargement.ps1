
$ErrorActionPreference = "Stop"

# ==========================================
# Issue #29 - Test automatique TaskFlow
# Verification du rechargement des taches
# ==========================================

# 1. Definir les chemins
$projet = Split-Path $PSScriptRoot -Parent
$test = Join-Path $PSScriptRoot "execution-auto"
$data = Join-Path $test "data"
$bin = Join-Path $test "bin"

# 2. Creer les dossiers de test
New-Item -ItemType Directory -Force $data | Out-Null
New-Item -ItemType Directory -Force $bin | Out-Null

# 3. Preparer le fichier CSV sans BOM
$source = Join-Path $PSScriptRoot "donnees\taches_v1.0.0.csv"
$destination = Join-Path $data "taches.csv"

if (-not (Test-Path $source)) {
    throw "ECHEC : fichier CSV introuvable"
}

$contenu = [System.IO.File]::ReadAllText($source)

# Supprimer les caracteres invisibles eventuels au debut
$contenu = $contenu.TrimStart(
    [char]0xFEFF,
    [char]0x000D,
    [char]0x000A
)

# Verifier l'en-tete
$enteteAttendu = "id,titre,priorite,echeance,statut"
$lignes = @($contenu -split "\r?\n")

if ($lignes[0] -cne $enteteAttendu) {
    throw "ECHEC : en-tete CSV source invalide : '$($lignes[0])'"
}

# Ecriture sans BOM
[System.IO.File]::WriteAllText(
    $destination,
    $contenu,
    [System.Text.UTF8Encoding]::new($false)
)

Write-Host "SUCCES : fichier CSV de test prepare"



# 4. Compiler les fichiers Java
$javaFiles = @(
    Get-ChildItem (Join-Path $projet "src") -Filter "*.java" |
    Select-Object -ExpandProperty FullName
)

if ($javaFiles.Count -eq 0) {
    throw "ECHEC : aucun fichier Java trouve"
}

# Compilation en utilisant le dossier src du projet
& javac -encoding UTF-8 -d $bin @javaFiles

if ($LASTEXITCODE -ne 0) {
    throw "ECHEC : compilation Java"
}

Write-Host "SUCCES : compilation Java"

# 5. Executer TaskFlow dans le dossier isole
Push-Location $test

try {
    $ancienMode = $ErrorActionPreference
    $ErrorActionPreference = "Continue"

    try {
        # Option 4 : afficher les taches
        # Option 0 : quitter
        $resultat = "4`n0`n" | & java -cp $bin Main 2>&1 |
            Out-String

        $codeSortie = $LASTEXITCODE
    }
    finally {
        $ErrorActionPreference = $ancienMode
    }
}
finally {
    Pop-Location
}

# 6. Afficher le resultat complet
Write-Host ""
Write-Host "=== RESULTAT DU PROGRAMME ==="
Write-Host $resultat
Write-Host "=== FIN DU RESULTAT ==="
Write-Host ""

# 7. Verifier le code de sortie Java
if ($codeSortie -ne 0) {
    throw "ECHEC : execution Java (code $codeSortie)"
}


# 8. Verifier les taches rechargees
$texte = [string]$resultat

Write-Host "=== VERIFICATION DU RECHARGEMENT ==="

if ($texte -match "Total\s*:\s*3\b") {
    Write-Host "SUCCES : 3 taches rechargees correctement"
    Write-Host "TEST AUTOMATIQUE TERMINE AVEC SUCCES"
}
else {
    Write-Host "Le total de 3 taches n'a pas ete trouve."
    Write-Host "Voici la sortie du programme :"
    Write-Host $texte
    throw "ECHEC : le total attendu est 3"
}

# 9. Verifier les identifiants des taches
Write-Host ""
Write-Host "=== VERIFICATION DES IDENTIFIANTS ==="

$ids = @(
    [regex]::Matches(
        $texte,
        '(?m)^\s*#(\d+)\s*\|'
    ) | ForEach-Object {
        [int]$_.Groups[1].Value
    }
)

if ($ids.Count -ne 3) {
    throw "ECHEC : nombre d'identifiants incorrect"
}

if (($ids | Sort-Object -Unique).Count -ne 3) {
    throw "ECHEC : identifiants dupliques"
}

if (($ids -join ",") -ne "1,2,3") {
    throw "ECHEC : identifiants inattendus"
}

Write-Host "SUCCES : identifiants 1, 2 et 3 uniques"
