param(
    [switch]$EnregistrerReference,
    [string]$ComparerAvec = ""
)

$ErrorActionPreference = 'Stop'

# Issue #29 - creation, sauvegarde, rechargement et non-regression
# Executer depuis n'importe quel dossier :
# & "<projet>\verification\tester_sauvegarde_rechargement.ps1"

$projet = Split-Path -Parent $PSScriptRoot
$source = Join-Path $PSScriptRoot 'donnees\taches_v1.0.0.csv'
$travail = Join-Path $PSScriptRoot 'execution-auto-sauvegarde'
$data = Join-Path $travail 'data'
$bin = Join-Path $travail 'bin'
$resultats = Join-Path $PSScriptRoot 'resultats'
$csv = Join-Path $data 'taches.csv'
$titre = 'Nouvelle tache de verification'
$entete = 'id,titre,priorite,echeance,statut'
$utf8 = [System.Text.UTF8Encoding]::new($false)

function Verifier($condition, $message) {
    if (-not $condition) { throw "ECHEC : $message" }
    Write-Host "OK : $message"
}

function Lancer-TaskFlow([string]$entrees) {
    $demarrage = New-Object System.Diagnostics.ProcessStartInfo
    $demarrage.FileName = 'java'
    $demarrage.Arguments = '-cp "' + $bin + '" Main'
    $demarrage.WorkingDirectory = $travail
    $demarrage.UseShellExecute = $false
    $demarrage.RedirectStandardInput = $true
    $demarrage.RedirectStandardOutput = $true
    $demarrage.RedirectStandardError = $true
    $demarrage.CreateNoWindow = $true

    $processus = New-Object System.Diagnostics.Process
    $processus.StartInfo = $demarrage
    if (-not $processus.Start()) { throw 'Impossible de lancer Java' }
    try {
        $processus.StandardInput.Write($entrees)
        $processus.StandardInput.Close()
        # Les sorties attendues sont petites ; lire stdout avant stderr est adapte ici.
        $stdout = $processus.StandardOutput.ReadToEnd()
        $stderr = $processus.StandardError.ReadToEnd()
        $processus.WaitForExit()
        return [pscustomobject]@{ Code = $processus.ExitCode; Texte = ($stdout + "`n" + $stderr) }
    }
    finally { $processus.Dispose() }
}

if (-not (Test-Path -LiteralPath $source)) { throw "CSV de test absent : $source" }
New-Item -ItemType Directory -Path $data, $bin, $resultats -Force | Out-Null

# Nettoyer BOM, lignes vides initiales et BOM reutilise par erreur.
$lignes = @([System.IO.File]::ReadAllLines($source) | ForEach-Object { $_.TrimStart([char]0xFEFF) } | Where-Object { $_.Trim() -ne '' })
Verifier ($lignes.Count -eq 4) 'jeu de reference : 1 en-tete et 3 taches'
Verifier ($lignes[0] -ceq $entete) 'en-tete CSV exact'
[System.IO.File]::WriteAllLines($csv, [string[]]$lignes, $utf8)

# Compiler la version presente dans le dossier src (sans modifier src).
$fichiers = @(Get-ChildItem (Join-Path $projet 'src') -Filter '*.java' -File | Select-Object -ExpandProperty FullName)
Verifier ($fichiers.Count -gt 0) 'fichiers Java presents'
& javac -encoding UTF-8 -d $bin @fichiers
if ($LASTEXITCODE -ne 0) { throw 'ECHEC : compilation Java' }
Write-Host 'OK : compilation Java'

# Premier demarrage : afficher, puis quitter.
$avant = Lancer-TaskFlow "4`n0`n"
Verifier ($avant.Code -eq 0) 'premier demarrage sans erreur'
Verifier ($avant.Texte -match 'Total\s*:\s*3\b') '3 taches chargees au premier demarrage'

# Deuxieme demarrage : creer un titre, sauvegarder (9), quitter (0).
$creation = Lancer-TaskFlow "1`n$titre`n9`n0`n"
Verifier ($creation.Code -eq 0) 'creation et sauvegarde executees'
Verifier ($creation.Texte -match '(?i)identifiant\s*#4\b') 'nouvelle tache avec identifiant 4'

# Controler le CSV sur disque apres sauvegarde.
Verifier (Test-Path -LiteralPath $csv) 'CSV de sauvegarde present'
$enregistrements = @(Import-Csv -LiteralPath $csv -Encoding UTF8)
Verifier ($enregistrements.Count -eq 4) '4 lignes de taches sauvegardees'
$ids = @($enregistrements | ForEach-Object { $_.id })
Verifier ((@($ids | Select-Object -Unique).Count -eq 4) -and (($ids | Sort-Object) -join ',' -eq '1,2,3,4')) 'identifiants 1,2,3,4 sans doublon'
$quatre = @($enregistrements | Where-Object { $_.id -eq '4' -and $_.titre -eq $titre })
Verifier ($quatre.Count -eq 1) 'titre de la tache 4 conserve dans le CSV'

# Troisieme demarrage : lire le CSV sauvegarde sans le reinitialiser.
$apres = Lancer-TaskFlow "4`n0`n"
Verifier ($apres.Code -eq 0) 'redemarrage sans erreur'
Verifier ($apres.Texte -match 'Total\s*:\s*4\b') '4 taches retrouvees apres redemarrage'
Verifier ($apres.Texte -match '(?m)^\s*#4\s*\|' -and $apres.Texte.Contains($titre)) 'tache 4 affichee apres redemarrage'

# Preparer une empreinte stable des donnees : comparable sur deux versions de code.
$empreinte = @($enregistrements | Sort-Object { [int]$_.id } | ForEach-Object {
    '{0}|{1}|{2}|{3}|{4}' -f $_.id, $_.titre, $_.priorite, $_.echeance, $_.statut
})
$gitCommande = Get-Command git -ErrorAction SilentlyContinue

if ($gitCommande) {
    $revision = (& git -C $projet rev-parse --short HEAD 2>$null)
} else {
    $revision = "Git non disponible"
}
$rapport = [pscustomobject]@{
    Test = 'Issue 29 - creation-sauvegarde-rechargement'
    Revision = [string]$revision
    Date = (Get-Date).ToString('yyyy-MM-dd HH:mm:ss')
    Taches = 4
    Enregistrements = $empreinte
}
$rapportPath = Join-Path $resultats 'dernier-resultat.json'
$rapport | ConvertTo-Json -Depth 4 | Set-Content -LiteralPath $rapportPath -Encoding UTF8
Write-Host "OK : rapport cree : $rapportPath"

if ($EnregistrerReference) {
    $reference = Join-Path $resultats 'reference-avant-refactoring.json'
    if (Test-Path -LiteralPath $reference) { throw "Reference deja presente : $reference (ne pas l'ecraser)" }
    $rapport | ConvertTo-Json -Depth 4 | Set-Content -LiteralPath $reference -Encoding UTF8
    Write-Host "REFERENCE ENREGISTREE : $reference"
}

if ($ComparerAvec -ne '') {
    if (-not (Test-Path -LiteralPath $ComparerAvec)) { throw "Reference introuvable : $ComparerAvec" }
    $attendu = Get-Content -LiteralPath $ComparerAvec -Raw | ConvertFrom-Json
    $difference = @(Compare-Object -ReferenceObject @($attendu.Enregistrements) -DifferenceObject @($rapport.Enregistrements))
    Verifier ($difference.Count -eq 0) 'sorties CSV identiques a la reference'
}

Write-Host 'SUCCES : CREATION, SAUVEGARDE ET RECHARGEMENT VALIDES'
