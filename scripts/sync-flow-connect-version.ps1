param(
    [Parameter(Mandatory = $true)]
    [string]$RootPath,

    [Parameter(Mandatory = $true)]
    [string]$GroupId,

    [Parameter(Mandatory = $true)]
    [string]$ArtifactId,

    [Parameter(Mandatory = $true)]
    [string]$CurrentVersion
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

function Get-BumpedVersion {
    param(
        [Parameter(Mandatory = $true)]
        [string]$Version
    )

    $match = [regex]::Match($Version, '^(?<base>\d+(?:\.\d+)*)(?<suffix>[-+].*)?$')
    if (-not $match.Success) {
        throw "Version '$Version' is not numeric-dot based. Expected format like 1.2.3 or 1.2.3-SNAPSHOT."
    }

    $segments = $match.Groups['base'].Value.Split('.')
    $lastIndex = $segments.Length - 1
    $segments[$lastIndex] = ([int]$segments[$lastIndex] + 1).ToString()

    return ($segments -join '.') + $match.Groups['suffix'].Value
}

function Update-DependentPom {
    param(
        [Parameter(Mandatory = $true)]
        [string]$PomPath,

        [Parameter(Mandatory = $true)]
        [string]$DependencyGroupId,

        [Parameter(Mandatory = $true)]
        [string]$DependencyArtifactId,

        [Parameter(Mandatory = $true)]
        [string]$DependencyVersion
    )

    $xmlDoc = New-Object System.Xml.XmlDocument
    $xmlDoc.PreserveWhitespace = $true
    $xmlDoc.Load($PomPath)

    $namespaceManager = New-Object System.Xml.XmlNamespaceManager($xmlDoc.NameTable)
    $namespaceManager.AddNamespace('m', 'http://maven.apache.org/POM/4.0.0')

    $versionNodes = $xmlDoc.SelectNodes("//m:dependency[m:groupId='$DependencyGroupId' and m:artifactId='$DependencyArtifactId']/m:version", $namespaceManager)

    if ($null -eq $versionNodes -or $versionNodes.Count -eq 0) {
        return $null
    }

    $dependencyChanged = $false
    foreach ($versionNode in $versionNodes) {
        $versionText = $versionNode.InnerText.Trim()
        $propertyMatch = [regex]::Match($versionText, '^\$\{(?<prop>[^}]+)\}$')

        if ($propertyMatch.Success) {
            $propertyName = $propertyMatch.Groups['prop'].Value
            $propertyNode = $xmlDoc.SelectSingleNode("/m:project/m:properties/m:$propertyName", $namespaceManager)
            if ($null -eq $propertyNode) {
                $propertyNode = $xmlDoc.SelectSingleNode("/m:project/m:properties/*[local-name()='$propertyName']", $namespaceManager)
            }

            if ($null -eq $propertyNode) {
                if ($versionText -ne $DependencyVersion) {
                    $versionNode.InnerText = $DependencyVersion
                    $dependencyChanged = $true
                }
            } elseif ($propertyNode.InnerText -ne $DependencyVersion) {
                $propertyNode.InnerText = $DependencyVersion
                $dependencyChanged = $true
            }
        } elseif ($versionText -ne $DependencyVersion) {
            $versionNode.InnerText = $DependencyVersion
            $dependencyChanged = $true
        }
    }

    if (-not $dependencyChanged) {
        return [pscustomobject]@{
            PomPath = $PomPath
            DependencyUpdated = $false
            ProjectVersionBumped = $false
            PreviousProjectVersion = $null
            NewProjectVersion = $null
        }
    }

    $projectVersionBumped = $false
    $previousProjectVersion = $null
    $newProjectVersion = $null

    $projectVersionNode = $xmlDoc.SelectSingleNode('/m:project/m:version', $namespaceManager)
    if ($null -ne $projectVersionNode) {
        $previousProjectVersion = $projectVersionNode.InnerText
        $newProjectVersion = Get-BumpedVersion -Version $previousProjectVersion
        if ($previousProjectVersion -ne $newProjectVersion) {
            $projectVersionNode.InnerText = $newProjectVersion
            $projectVersionBumped = $true
        }
    }

    $xmlDoc.Save($PomPath)

    return [pscustomobject]@{
        PomPath = $PomPath
        DependencyUpdated = $true
        ProjectVersionBumped = $projectVersionBumped
        PreviousProjectVersion = $previousProjectVersion
        NewProjectVersion = $newProjectVersion
    }
}

$resolvedRootPath = [System.IO.Path]::GetFullPath($RootPath)
$targetVersion = $CurrentVersion

$allPomFiles = Get-ChildItem -Path $resolvedRootPath -Filter pom.xml -Recurse -File |
    Where-Object {
        $_.FullName -notlike "*\\target\\*"
    }

$updatedPomResults = New-Object System.Collections.Generic.List[object]

foreach ($pomFile in $allPomFiles) {
    $updateResult = Update-DependentPom -PomPath $pomFile.FullName -DependencyGroupId $GroupId -DependencyArtifactId $ArtifactId -DependencyVersion $targetVersion
    if ($null -ne $updateResult -and $updateResult.DependencyUpdated) {
        $updatedPomResults.Add($updateResult)
    }
}

Write-Host "Flow Connect version sync complete."
Write-Host "Dependency version applied: ${GroupId}:${ArtifactId}:${targetVersion}"
Write-Host "Updated dependent pom count: $($updatedPomResults.Count)"
if ($updatedPomResults.Count -gt 0) {
    Write-Host "Updated files:"
    foreach ($result in $updatedPomResults) {
        if ($result.ProjectVersionBumped) {
            Write-Host " - $($result.PomPath) [project version: $($result.PreviousProjectVersion) -> $($result.NewProjectVersion)]"
        } else {
            Write-Host " - $($result.PomPath) [project version unchanged]"
        }
    }
}
