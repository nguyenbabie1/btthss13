param(
    [string]$Source = "04-system-design-srs.md",
    [string]$OutDir = "dist"
)

$ErrorActionPreference = "Stop"

$root = (Resolve-Path ".").Path
$outPath = Join-Path $root $OutDir
$assetPath = Join-Path $outPath "assets"
$docxFile = Join-Path $outPath "System_Design_SRS.docx"
$tmp = Join-Path $outPath "docx-build"

if (Test-Path $tmp) { Remove-Item -LiteralPath $tmp -Recurse -Force }
New-Item -ItemType Directory -Force -Path (Join-Path $tmp "_rels") | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $tmp "word\_rels") | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $tmp "word\media") | Out-Null

Copy-Item -LiteralPath (Join-Path $assetPath "use-case-diagram.png") -Destination (Join-Path $tmp "word\media\use-case-diagram.png") -Force
Copy-Item -LiteralPath (Join-Path $assetPath "erd-diagram.png") -Destination (Join-Path $tmp "word\media\erd-diagram.png") -Force

function X([string]$text) {
    if ($null -eq $text) { return "" }
    return [System.Security.SecurityElement]::Escape($text)
}

function Clean-Inline([string]$text) {
    $s = $text -replace '\*\*(.+?)\*\*', '$1'
    $s = $s -replace '`([^`]+)`', '$1'
    return $s
}

function Para([string]$text, [string]$kind = "normal") {
    $text = X (Clean-Inline $text)
    if ($kind -eq "title") {
        return "<w:p><w:pPr><w:jc w:val='center'/><w:spacing w:after='220'/></w:pPr><w:r><w:rPr><w:b/><w:color w:val='0F172A'/><w:sz w:val='44'/></w:rPr><w:t xml:space='preserve'>$text</w:t></w:r></w:p>"
    }
    if ($kind -eq "h2") {
        return "<w:p><w:pPr><w:spacing w:before='260' w:after='120'/></w:pPr><w:r><w:rPr><w:b/><w:color w:val='12305F'/><w:sz w:val='30'/></w:rPr><w:t xml:space='preserve'>$text</w:t></w:r></w:p>"
    }
    if ($kind -eq "h3") {
        return "<w:p><w:pPr><w:spacing w:before='180' w:after='90'/></w:pPr><w:r><w:rPr><w:b/><w:color w:val='1E3A8A'/><w:sz w:val='25'/></w:rPr><w:t xml:space='preserve'>$text</w:t></w:r></w:p>"
    }
    if ($kind -eq "bullet") {
        return "<w:p><w:pPr><w:ind w:left='360' w:hanging='180'/><w:spacing w:after='70'/></w:pPr><w:r><w:t xml:space='preserve'>- $text</w:t></w:r></w:p>"
    }
    if ($kind -eq "caption") {
        return "<w:p><w:pPr><w:jc w:val='center'/><w:spacing w:after='160'/></w:pPr><w:r><w:rPr><w:i/><w:color w:val='475569'/><w:sz w:val='19'/></w:rPr><w:t xml:space='preserve'>$text</w:t></w:r></w:p>"
    }
    return "<w:p><w:pPr><w:spacing w:after='90'/></w:pPr><w:r><w:rPr><w:sz w:val='21'/></w:rPr><w:t xml:space='preserve'>$text</w:t></w:r></w:p>"
}

function TableXml([System.Collections.Generic.List[string]]$tableLines) {
    if ($tableLines.Count -eq 0) { return "" }
    $rows = @()
    foreach ($line in $tableLines) {
        $trim = $line.Trim()
        if ($trim -match '^\|?[\s:\-\|]+\|?$') { continue }
        $rows += ,($trim.Trim('|').Split('|') | ForEach-Object { Clean-Inline $_.Trim() })
    }
    if ($rows.Count -eq 0) { return "" }
    $xml = "<w:tbl><w:tblPr><w:tblW w:w='0' w:type='auto'/><w:tblBorders><w:top w:val='single' w:sz='4' w:color='CBD5E1'/><w:left w:val='single' w:sz='4' w:color='CBD5E1'/><w:bottom w:val='single' w:sz='4' w:color='CBD5E1'/><w:right w:val='single' w:sz='4' w:color='CBD5E1'/><w:insideH w:val='single' w:sz='4' w:color='CBD5E1'/><w:insideV w:val='single' w:sz='4' w:color='CBD5E1'/></w:tblBorders></w:tblPr>"
    for ($r = 0; $r -lt $rows.Count; $r++) {
        $xml += "<w:tr>"
        foreach ($cell in $rows[$r]) {
            $shade = if ($r -eq 0) { "<w:shd w:fill='EAF1FF'/>" } else { "" }
            $bold1 = if ($r -eq 0) { "<w:b/>" } else { "" }
            $xml += "<w:tc><w:tcPr><w:tcW w:w='2200' w:type='dxa'/>$shade</w:tcPr><w:p><w:r><w:rPr>$bold1<w:sz w:val='17'/></w:rPr><w:t xml:space='preserve'>$(X $cell)</w:t></w:r></w:p></w:tc>"
        }
        $xml += "</w:tr>"
    }
    $xml += "</w:tbl>"
    return $xml
}

function ImageXml([string]$rid, [int64]$cx, [int64]$cy, [string]$name) {
@"
<w:p>
  <w:pPr><w:jc w:val="center"/><w:spacing w:before="120" w:after="90"/></w:pPr>
  <w:r>
    <w:drawing>
      <wp:inline distT="0" distB="0" distL="0" distR="0" xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing">
        <wp:extent cx="$cx" cy="$cy"/>
        <wp:docPr id="$($rid -replace 'rId','')" name="$(X $name)"/>
        <a:graphic xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main">
          <a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture">
            <pic:pic xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture">
              <pic:nvPicPr><pic:cNvPr id="0" name="$(X $name)"/><pic:cNvPicPr/></pic:nvPicPr>
              <pic:blipFill><a:blip r:embed="$rid"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill>
              <pic:spPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="$cx" cy="$cy"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom></pic:spPr>
            </pic:pic>
          </a:graphicData>
        </a:graphic>
      </wp:inline>
    </w:drawing>
  </w:r>
</w:p>
"@
}

$parts = [System.Collections.Generic.List[string]]::new()
$table = [System.Collections.Generic.List[string]]::new()
$para = [System.Collections.Generic.List[string]]::new()
$inMermaid = $false
$diagramIndex = 0

function Flush-Para {
    if ($script:para.Count -gt 0) {
        $script:parts.Add((Para (($script:para -join ' ').Trim())))
        $script:para.Clear()
    }
}

function Flush-Table {
    if ($script:table.Count -gt 0) {
        $script:parts.Add((TableXml $script:table))
        $script:table.Clear()
    }
}

$sourcePath = Join-Path $root $Source
$htmlSourcePath = Join-Path $outPath "System_Design_SRS.html"
$builtFromHtml = $false

if (-not (Test-Path $sourcePath)) {
    if (-not (Test-Path $htmlSourcePath)) {
        throw "Could not find Markdown source or exported HTML source."
    }
    $builtFromHtml = $true
    $htmlText = [System.IO.File]::ReadAllText($htmlSourcePath, [System.Text.Encoding]::UTF8)
    $bodyMatch = [regex]::Match($htmlText, '<body>(.*)</body>', [System.Text.RegularExpressions.RegexOptions]::Singleline)
    $body = if ($bodyMatch.Success) { $bodyMatch.Groups[1].Value } else { $htmlText }
    $tokenPattern = '<section\b.*?</section>|<h1\b[^>]*>.*?</h1>|<h2\b[^>]*>.*?</h2>|<h3\b[^>]*>.*?</h3>|<p\b[^>]*>.*?</p>|<ul>\s*<li>.*?</li>\s*</ul>|<table>.*?</table>|<figure\b.*?</figure>'
    $tokens = [regex]::Matches($body, $tokenPattern, [System.Text.RegularExpressions.RegexOptions]::Singleline)
    $figureIndex = 0
    foreach ($m in $tokens) {
        $token = $m.Value
        if ($token -like '<section*') {
            $h1 = [regex]::Match($token, '<h1[^>]*>(.*?)</h1>', [System.Text.RegularExpressions.RegexOptions]::Singleline)
            if ($h1.Success) { $parts.Add((Para ([System.Net.WebUtility]::HtmlDecode(($h1.Groups[1].Value -replace '<[^>]+>',''))) "title")) }
            $parts.Add((Para "System Design & Software Requirements Specification" "h3"))
            continue
        }
        if ($token -match '^<h2') {
            $parts.Add((Para ([System.Net.WebUtility]::HtmlDecode(($token -replace '<[^>]+>',''))) "h2"))
            continue
        }
        if ($token -match '^<h3') {
            $parts.Add((Para ([System.Net.WebUtility]::HtmlDecode(($token -replace '<[^>]+>',''))) "h3"))
            continue
        }
        if ($token -match '^<p') {
            $parts.Add((Para ([System.Net.WebUtility]::HtmlDecode(($token -replace '<[^>]+>','')))))
            continue
        }
        if ($token -match '^<ul') {
            $parts.Add((Para ([System.Net.WebUtility]::HtmlDecode(($token -replace '<[^>]+>',''))) "bullet"))
            continue
        }
        if ($token -match '^<table') {
            $tableLines = [System.Collections.Generic.List[string]]::new()
            $rowMatches = [regex]::Matches($token, '<tr>(.*?)</tr>', [System.Text.RegularExpressions.RegexOptions]::Singleline)
            foreach ($row in $rowMatches) {
                $cells = @()
                $cellMatches = [regex]::Matches($row.Groups[1].Value, '<t[hd][^>]*>(.*?)</t[hd]>', [System.Text.RegularExpressions.RegexOptions]::Singleline)
                foreach ($cell in $cellMatches) {
                    $cells += [System.Net.WebUtility]::HtmlDecode(($cell.Groups[1].Value -replace '<[^>]+>','')).Trim()
                }
                if ($cells.Count -gt 0) { $tableLines.Add("| " + ($cells -join " | ") + " |") }
                if ($tableLines.Count -eq 1) { $tableLines.Add("|" + (($cells | ForEach-Object { "---" }) -join "|") + "|") }
            }
            $parts.Add((TableXml $tableLines))
            continue
        }
        if ($token -match '^<figure') {
            $figureIndex++
            if ($figureIndex -eq 1) {
                $parts.Add((ImageXml "rId1" 6217920 4059930 "Use Case Diagram"))
                $parts.Add((Para "Figure 1. Use Case Diagram - Karaoke Booking & POS." "caption"))
            } else {
                $parts.Add((ImageXml "rId2" 6217920 5450838 "Entity Relationship Diagram"))
                $parts.Add((Para "Figure 2. Entity Relationship Diagram - Karaoke Booking & POS." "caption"))
            }
            continue
        }
    }
}

if (-not $builtFromHtml) {
$lines = [System.IO.File]::ReadAllLines($sourcePath, [System.Text.Encoding]::UTF8)
foreach ($line in $lines) {
    if ($inMermaid) {
        if ($line.Trim() -eq '```') {
            $inMermaid = $false
            $diagramIndex++
            if ($diagramIndex -eq 1) {
                $parts.Add((ImageXml "rId1" 6217920 4059930 "Use Case Diagram"))
                $parts.Add((Para "Figure 1. Use Case Diagram - Karaoke Booking & POS." "caption"))
            } else {
                $parts.Add((ImageXml "rId2" 6217920 5450838 "Entity Relationship Diagram"))
                $parts.Add((Para "Figure 2. Entity Relationship Diagram - Karaoke Booking & POS." "caption"))
            }
        }
        continue
    }
    if ($line.Trim() -eq '```mermaid') {
        Flush-Para
        Flush-Table
        $inMermaid = $true
        continue
    }
    if (($line.Trim() -like "Ghi*Mermaid*") -or ($line.Trim() -like "Ghi*render*")) { continue }
    if ($line.Trim() -match '^\|') {
        Flush-Para
        $table.Add($line)
        continue
    }
    Flush-Table
    if ([string]::IsNullOrWhiteSpace($line)) {
        Flush-Para
        continue
    }
    if ($line -match '^(#{1,6})\s+(.+)$') {
        Flush-Para
        $level = $Matches[1].Length
        $text = $Matches[2]
        if ($level -eq 1) {
            $parts.Add((Para $text "title"))
            $parts.Add((Para "System Design & Software Requirements Specification" "h3"))
        } elseif ($level -eq 2) {
            $parts.Add((Para $text "h2"))
        } else {
            $parts.Add((Para $text "h3"))
        }
        continue
    }
    if ($line.TrimStart() -match '^- (.+)$') {
        Flush-Para
        $parts.Add((Para $Matches[1] "bullet"))
        continue
    }
    $para.Add($line.Trim())
}
Flush-Para
Flush-Table
}

$documentXml = @"
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <w:body>
$($parts -join "`n")
    <w:sectPr>
      <w:pgSz w:w="11906" w:h="16838"/>
      <w:pgMar w:top="900" w:right="720" w:bottom="900" w:left="720" w:header="360" w:footer="360" w:gutter="0"/>
    </w:sectPr>
  </w:body>
</w:document>
"@

$contentTypes = @'
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Default Extension="png" ContentType="image/png"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>
'@

$rootRels = @'
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>
'@

$docRels = @'
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="media/use-case-diagram.png"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="media/erd-diagram.png"/>
</Relationships>
'@

[System.IO.File]::WriteAllText((Join-Path $tmp "[Content_Types].xml"), $contentTypes, [System.Text.UTF8Encoding]::new($false))
[System.IO.File]::WriteAllText((Join-Path $tmp "_rels\.rels"), $rootRels, [System.Text.UTF8Encoding]::new($false))
[System.IO.File]::WriteAllText((Join-Path $tmp "word\document.xml"), $documentXml, [System.Text.UTF8Encoding]::new($false))
[System.IO.File]::WriteAllText((Join-Path $tmp "word\_rels\document.xml.rels"), $docRels, [System.Text.UTF8Encoding]::new($false))

if (Test-Path $docxFile) { Remove-Item -LiteralPath $docxFile -Force }
$zipFile = Join-Path $outPath "System_Design_SRS.zip"
if (Test-Path $zipFile) { Remove-Item -LiteralPath $zipFile -Force }
Compress-Archive -Path (Join-Path $tmp "*") -DestinationPath $zipFile -Force
Move-Item -LiteralPath $zipFile -Destination $docxFile -Force

Write-Host "DOCX: $docxFile"
