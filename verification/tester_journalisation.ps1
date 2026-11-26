$ErrorActionPreference = "Stop"
$racine = Split-Path -Parent $PSScriptRoot
$temp = Join-Path ([System.IO.Path]::GetTempPath()) ("TaskFlow-logs-" + [guid]::NewGuid().ToString("N"))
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
        if (-not $processus.Start()) { throw "Impossible de demarrer Java." }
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
    $classpath = (Join-Path $racine "target\classes") + ";" +
        (Join-Path $racine "target\dependency\*") + ";" + $temp
    & javac -encoding UTF-8 -cp $classpath -d $temp (Join-Path $PSScriptRoot "VerificationEchecSauvegarde.java")
    if ($LASTEXITCODE -ne 0) { throw "Echec de la compilation du test de sauvegarde." }

    $nominal = Join-Path $temp "nominal"
    New-Item -ItemType Directory -Path $nominal | Out-Null
    $resultat = Executer $nominal "ca.inf1763.taskflow.Main" "x`n1`n`nTitre confidentiel de verification`n5`n999`n5`n1`n5`n1`n9`n0`n"
    Verifier ($resultat.Code -eq 0 -and $resultat.Erreur -eq "") "execution normale sans journal dans la console d'erreur"
    $journal = [System.IO.File]::ReadAllText((Join-Path $nominal "logs\taskflow.log"), $utf8)
    Verifier ($journal -match '(?m)^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2} INFO\s+ca\.inf1763\.taskflow\.Main - ') "format date, niveau, classe et message"
    foreach ($texte in @("D.marrage de TaskFlow", "0 t.che.s. recharg.e.s.", "Option de menu invalide refus.e",
            "Titre vide refus.", "Identifiant inconnu : 999", "d.j. termin.e", "Sauvegarde r.ussie", "Arr.t de TaskFlow")) {
        Verifier ($journal -match $texte) "journal contient : $texte"
    }
    Verifier (-not $journal.Contains("Titre confidentiel de verification")) "titre absent du journal"
    Verifier ($resultat.Sortie -notmatch "D.marrage de TaskFlow") "journal absent de la sortie utilisateur"
    $resultat = Executer $nominal "ca.inf1763.taskflow.Main" "0`n"
    $journal = [System.IO.File]::ReadAllText((Join-Path $nominal "logs\taskflow.log"), $utf8)
    Verifier ($resultat.Code -eq 0 -and $journal -match "1 t.che.s. recharg.e.s.") "nombre de taches rechargees journalise"

    $corrompu = Join-Path $temp "corrompu"
    New-Item -ItemType Directory -Path (Join-Path $corrompu "data") -Force | Out-Null
    [System.IO.File]::WriteAllText((Join-Path $corrompu "data\taches.csv"), "Titre confidentiel de verification", $utf8)
    $resultat = Executer $corrompu "ca.inf1763.taskflow.Main" ""
    $journal = [System.IO.File]::ReadAllText((Join-Path $corrompu "logs\taskflow.log"), $utf8)
    Verifier ($resultat.Erreur.Contains("ERREUR CRITIQUE") -and $journal.Contains("ERROR") -and
        $journal.Contains("corrompu") -and $journal -match "Arr.t de TaskFlow") "corruption signalee et journalisee"
    Verifier (-not $journal.Contains("Titre confidentiel de verification")) "contenu corrompu absent du journal"

    $echec = Join-Path $temp "echec"
    New-Item -ItemType Directory -Path $echec | Out-Null
    New-Item -ItemType Directory -Path (Join-Path $echec "Titre confidentiel de verification") | Out-Null
    $resultat = Executer $echec "VerificationEchecSauvegarde" ""
    $journal = [System.IO.File]::ReadAllText((Join-Path $echec "logs\taskflow.log"), $utf8)
    Verifier ($resultat.Code -eq 0 -and $resultat.Sortie -match ".chec de la sauvegarde" -and
        $resultat.Sortie -notmatch "Sauvegarde r.ussie") "echec de sauvegarde affiche sans faux succes"
    Verifier ($journal.Contains("ERROR") -and $journal.Contains("FileNotFoundException")) "echec de sauvegarde journalise avec exception"
    Verifier (-not $journal.Contains("Titre confidentiel de verification")) "titre et chemin absents du journal d'erreur"
}
finally {
    if (Test-Path -LiteralPath $temp) {
        Remove-Item -LiteralPath $temp -Recurse -Force
    }
}
