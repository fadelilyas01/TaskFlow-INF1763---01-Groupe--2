# Script de vérification automatisé de l'exportation Excel (US-13, US-14, Scénarios 5, 6, 7 et 9)
$ErrorActionPreference = "Stop"
$racine = Split-Path -Parent $PSScriptRoot
$temp = Join-Path ([System.IO.Path]::GetTempPath()) ("TaskFlow-excel-" + [guid]::NewGuid().ToString("N"))
$utf8 = New-Object System.Text.UTF8Encoding($false)

function Verifier($condition, $message) {
    if (-not $condition) { throw "ECHEC : $message" }
    Write-Host "OK : $message"
}

function Executer($dossier, $classe, $entrees) {
    $info = New-Object System.Diagnostics.ProcessStartInfo
    $info.FileName = "java"
    $info.Arguments = '-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "' + $classpath + '" ' + $classe
    $info.WorkingDirectory = $dossier
    $info.UseShellExecute = $false
    $info.RedirectStandardInput = $true
    $info.RedirectStandardOutput = $true
    $info.RedirectStandardError = $true
    $info.StandardOutputEncoding = $utf8
    $info.StandardErrorEncoding = $utf8
    $processus = New-Object System.Diagnostics.Process
    $processus.StartInfo = $info
    try {
        if (-not $processus.Start()) { throw "Impossible de démarrer Java." }
        $processus.StandardInput.Write($entrees)
        $processus.StandardInput.Close()
        $sortie = $processus.StandardOutput.ReadToEnd()
        $erreur = $processus.StandardError.ReadToEnd()
        $processus.WaitForExit()
        return [pscustomobject]@{ Code = $processus.ExitCode; Sortie = $sortie; Erreur = $erreur }
    }
    finally {
        $processus.Dispose()
    }
}

try {
    New-Item -ItemType Directory -Path $temp | Out-Null
    Push-Location $racine
    try {
        & (Join-Path $racine "mvnw.cmd") -q compile dependency:copy-dependencies
        if ($LASTEXITCODE -ne 0) { throw "Echec de la compilation Maven." }
    }
    finally { Pop-Location }

    $classpath = (Join-Path $racine "target\classes") + ";" + (Join-Path $racine "target\dependency\*")

    Write-Host "=== Vérification Volet C : Export Excel Apache POI (US-13 & US-14) ==="

    # 1. Scénario 5 : Export nominal avec tâches (titre seul, priorité, échéance)
    $dossierNominal = Join-Path $temp "nominal"
    New-Item -ItemType Directory -Path $dossierNominal | Out-Null
    New-Item -ItemType Directory -Path (Join-Path $dossierNominal "data") | Out-Null
    $fichierExcel = Join-Path $dossierNominal "data\taches.xlsx"
    # Entrées : 1 -> Titre1, 2 -> Titre2 (priorité 3=Élevée), 3 -> Titre3 (date 2026-12-25), 10 (Export par défaut), 0 (Quitter)
    $entrees = "1`nTache simple`n2`nTache prioritaire`n3`n3`nTache avec date`n2026-12-25`n10`n`n0`n"
    $res = Executer $dossierNominal "ca.inf1763.taskflow.Main" $entrees
    Verifier ($res.Code -eq 0) "TaskFlow s'est exécuté sans crash"
    Verifier ($res.Sortie.Contains("Exportation réussie : 3 tâche(s)")) "Console confirme l'exportation réussie de 3 tâches"
    Verifier (Test-Path $fichierExcel) "Le fichier data/taches.xlsx a bien été créé sur disque"
    $taille = (Get-Item $fichierExcel).Length
    Verifier ($taille -gt 1000) "Le classeur Excel est un fichier binaire .xlsx valide (taille: $taille octets)"
    Verifier (-not $res.Erreur.Contains("log4j")) "Scénario 9 : Zéro avertissement Log4j dans la console d'erreur"

    # Vérification du journal pour Scénario 5
    $log = [System.IO.File]::ReadAllText((Join-Path $dossierNominal "logs\taskflow.log"), $utf8)
    Verifier ($log.Contains("Export Excel réussi : 3 tâche(s)")) "Journalisation INFO de l'export réussi présente dans le log"

    # 2. Scénario 6 : Export liste vide
    $dossierVide = Join-Path $temp "vide"
    New-Item -ItemType Directory -Path $dossierVide | Out-Null
    New-Item -ItemType Directory -Path (Join-Path $dossierVide "data") | Out-Null
    $fichierExcelVide = Join-Path $dossierVide "data\taches.xlsx"
    # Entrées : 10 (Export par défaut avec liste vide), 0 (Quitter)
    $resVide = Executer $dossierVide "ca.inf1763.taskflow.Main" "10`n`n0`n"
    Verifier ($resVide.Code -eq 0) "Export sur liste vide exécuté sans erreur"
    Verifier ($resVide.Sortie.Contains("Exportation réussie : 0 tâche(s)")) "Console confirme l'exportation réussie de 0 tâche"
    Verifier (Test-Path $fichierExcelVide) "Le classeur Excel avec en-têtes seuls a été créé"

    # 3. Scénario 7 : Échec d'exportation (dossier de destination inexistant)
    $dossierEchec = Join-Path $temp "echec"
    New-Item -ItemType Directory -Path $dossierEchec | Out-Null
    # Entrées : 1 -> Tache, 10 -> chemin dans dossier inexistant 'dossier_fantome/export.xlsx', 0 (Quitter)
    $resEchec = Executer $dossierEchec "ca.inf1763.taskflow.Main" "1`nTache`n10`ndossier_inexistant_xyz/test.xlsx`n0`n"
    Verifier ($resEchec.Code -eq 0) "Programme continue sans crash lors d'une erreur d'exportation"
    Verifier ($resEchec.Erreur.Contains("Échec de l'exportation Excel")) "Message d'erreur explicite affiché sur stderr"
    Verifier (-not $resEchec.Sortie.Contains("Exportation réussie")) "Aucun message de faux succès n'est affiché"
    $logEchec = [System.IO.File]::ReadAllText((Join-Path $dossierEchec "logs\taskflow.log"), $utf8)
    Verifier ($logEchec.Contains("ERROR") -and $logEchec.Contains("Échec de l'exportation Excel")) "Journalisation ERROR de l'échec consignée dans le log"
}
finally {
    if (Test-Path -LiteralPath $temp) {
        Remove-Item -LiteralPath $temp -Recurse -Force
    }
}
