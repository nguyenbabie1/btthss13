param(
    [string]$Source = "04-system-design-srs.md",
    [string]$OutDir = "dist"
)

$ErrorActionPreference = "Stop"

$root = (Resolve-Path ".").Path
$outPath = Join-Path $root $OutDir
$assetPath = Join-Path $outPath "assets"
New-Item -ItemType Directory -Force -Path $assetPath | Out-Null

function Enc([string]$text) {
    return [System.Net.WebUtility]::HtmlEncode($text)
}

function InlineMd([string]$text) {
    $encoded = Enc $text
    $encoded = [regex]::Replace($encoded, '\*\*(.+?)\*\*', '<strong>$1</strong>')
    $encoded = [regex]::Replace($encoded, '`([^`]+)`', '<code>$1</code>')
    return $encoded
}

function Add-TableHtml([System.Collections.Generic.List[string]]$html, [System.Collections.Generic.List[string]]$tableLines) {
    if ($tableLines.Count -eq 0) { return }
    $rows = @()
    foreach ($line in $tableLines) {
        $trim = $line.Trim()
        if ($trim -match "^\|?[\s:\-\|]+\|?$") { continue }
        $cells = $trim.Trim('|').Split('|') | ForEach-Object { InlineMd $_.Trim() }
        $rows += ,$cells
    }
    if ($rows.Count -eq 0) { return }
    $html.Add("<table>")
    $html.Add("<thead><tr>")
    foreach ($cell in $rows[0]) { $html.Add("<th>$cell</th>") }
    $html.Add("</tr></thead>")
    if ($rows.Count -gt 1) {
        $html.Add("<tbody>")
        for ($i = 1; $i -lt $rows.Count; $i++) {
            $html.Add("<tr>")
            foreach ($cell in $rows[$i]) { $html.Add("<td>$cell</td>") }
            $html.Add("</tr>")
        }
        $html.Add("</tbody>")
    }
    $html.Add("</table>")
}

function Build-UseCaseSvg {
@'
<svg xmlns="http://www.w3.org/2000/svg" width="1500" height="980" viewBox="0 0 1500 980">
  <defs>
    <marker id="arrow" markerWidth="10" markerHeight="10" refX="9" refY="3" orient="auto" markerUnits="strokeWidth"><path d="M0,0 L0,6 L9,3 z" fill="#334155"/></marker>
    <style>
      .title{font:700 30px Segoe UI,Arial;fill:#0f172a}.sub{font:600 18px Segoe UI,Arial;fill:#334155}
      .actor{fill:#fff7ed;stroke:#f97316;stroke-width:2}.actorText{font:700 16px Segoe UI,Arial;fill:#7c2d12;text-anchor:middle}
      .module{fill:#f8fafc;stroke:#94a3b8;stroke-width:1.5;rx:14}.moduleTitle{font:700 17px Segoe UI,Arial;fill:#0f172a}
      .uc{fill:#eff6ff;stroke:#2563eb;stroke-width:2}.ucText{font:600 14px Segoe UI,Arial;fill:#1e3a8a;text-anchor:middle}
      .line{stroke:#334155;stroke-width:1.5;fill:none;marker-end:url(#arrow)}.dash{stroke:#64748b;stroke-width:1.5;fill:none;stroke-dasharray:7 6;marker-end:url(#arrow)}
      .label{font:600 12px Segoe UI,Arial;fill:#475569}
    </style>
  </defs>
  <rect width="1500" height="980" fill="#ffffff"/>
  <text x="750" y="44" class="title" text-anchor="middle">Use Case Diagram - Karaoke Booking &amp; POS</text>

  <rect x="30" y="120" width="180" height="52" rx="24" class="actor"/><text x="120" y="153" class="actorText">Customer</text>
  <rect x="30" y="290" width="180" height="52" rx="24" class="actor"/><text x="120" y="323" class="actorText">Receptionist/Cashier</text>
  <rect x="30" y="510" width="180" height="52" rx="24" class="actor"/><text x="120" y="543" class="actorText">Room Staff</text>
  <rect x="1290" y="250" width="180" height="52" rx="24" class="actor"/><text x="1380" y="283" class="actorText">Branch Manager</text>
  <rect x="1290" y="520" width="180" height="52" rx="24" class="actor"/><text x="1380" y="553" class="actorText">System Admin</text>

  <rect x="270" y="85" width="960" height="70" class="module"/><text x="292" y="113" class="moduleTitle">Authentication</text>
  <ellipse cx="750" cy="122" rx="112" ry="25" class="uc"/><text x="750" y="127" class="ucText">Register / Login</text>

  <rect x="270" y="185" width="960" height="210" class="module"/><text x="292" y="214" class="moduleTitle">Booking &amp; Check-in Management</text>
  <ellipse cx="440" cy="260" rx="125" ry="28" class="uc"/><text x="440" y="265" class="ucText">Search Available Room</text>
  <ellipse cx="720" cy="260" rx="108" ry="28" class="uc"/><text x="720" y="265" class="ucText">Create Booking</text>
  <ellipse cx="1000" cy="260" rx="118" ry="28" class="uc"/><text x="1000" y="265" class="ucText">Confirm Booking</text>
  <ellipse cx="440" cy="335" rx="108" ry="28" class="uc"/><text x="440" y="340" class="ucText">Cancel Booking</text>
  <ellipse cx="720" cy="335" rx="116" ry="28" class="uc"/><text x="720" y="340" class="ucText">Check-in Customer</text>
  <ellipse cx="1000" cy="335" rx="122" ry="28" class="uc"/><text x="1000" y="340" class="ucText">Check-out Customer</text>

  <rect x="270" y="425" width="420" height="170" class="module"/><text x="292" y="454" class="moduleTitle">Branch, Room &amp; Room Type</text>
  <ellipse cx="420" cy="510" rx="96" ry="27" class="uc"/><text x="420" y="515" class="ucText">Manage Room</text>
  <ellipse cx="565" cy="510" rx="104" ry="27" class="uc"/><text x="565" y="515" class="ucText">Manage Branch</text>
  <ellipse cx="490" cy="565" rx="124" ry="27" class="uc"/><text x="490" y="570" class="ucText">Update Room Status</text>

  <rect x="735" y="425" width="495" height="170" class="module"/><text x="757" y="454" class="moduleTitle">POS Service Ordering</text>
  <ellipse cx="890" cy="510" rx="132" ry="28" class="uc"/><text x="890" y="515" class="ucText">Order Food/Drink</text>
  <ellipse cx="1080" cy="510" rx="130" ry="28" class="uc"/><text x="1080" y="515" class="ucText">Manage Service Items</text>

  <rect x="270" y="630" width="460" height="145" class="module"/><text x="292" y="659" class="moduleTitle">Invoice &amp; Payment Management</text>
  <ellipse cx="430" cy="715" rx="112" ry="28" class="uc"/><text x="430" y="720" class="ucText">Generate Invoice</text>
  <ellipse cx="585" cy="715" rx="112" ry="28" class="uc"/><text x="585" y="720" class="ucText">Process Payment</text>

  <rect x="780" y="630" width="450" height="145" class="module"/><text x="802" y="659" class="moduleTitle">User, Role &amp; Report</text>
  <ellipse cx="925" cy="715" rx="135" ry="28" class="uc"/><text x="925" y="720" class="ucText">Manage Users and Roles</text>
  <ellipse cx="1100" cy="715" rx="118" ry="28" class="uc"/><text x="1100" y="720" class="ucText">View Revenue Report</text>

  <path d="M210 146 C360 130 520 125 638 122" class="line"/><path d="M210 146 C300 180 340 220 440 260" class="line"/><path d="M210 146 C420 170 575 210 720 260" class="line"/><path d="M210 146 C320 220 350 295 440 335" class="line"/>
  <path d="M210 316 C390 210 610 145 638 122" class="line"/><path d="M210 316 C300 280 340 265 315 260" class="line"/><path d="M210 316 C405 275 560 260 612 260" class="line"/><path d="M210 316 C500 250 820 250 882 260" class="line"/><path d="M210 316 C360 335 380 335 332 335" class="line"/><path d="M210 316 C420 320 570 330 604 335" class="line"/><path d="M210 316 C505 360 840 350 878 335" class="line"/><path d="M210 316 C300 520 350 680 430 715" class="line"/><path d="M210 316 C390 545 520 665 585 715" class="line"/>
  <path d="M210 536 C410 360 630 170 638 122" class="line"/><path d="M210 536 C480 515 700 510 758 510" class="line"/><path d="M210 536 C300 550 375 560 366 565" class="line"/>
  <path d="M1290 276 C1090 230 880 160 862 122" class="line"/><path d="M1290 276 C1050 335 670 455 516 510" class="line"/><path d="M1290 276 C1200 370 1130 465 1080 510" class="line"/><path d="M1290 276 C1190 430 1130 610 1100 715" class="line"/>
  <path d="M1290 546 C1060 370 840 175 862 122" class="line"/><path d="M1290 546 C1060 470 700 510 669 510" class="line"/><path d="M1290 546 C1200 515 780 510 697 510" class="line"/><path d="M1290 546 C1190 600 1040 680 925 715" class="line"/><path d="M1290 546 C1240 610 1180 675 1100 715" class="line"/>
  <path d="M620 260 C560 260 520 260 565 260" class="dash"/><text x="555" y="246" class="label">&lt;&lt;include&gt;&gt;</text>
  <path d="M810 335 C865 310 920 290 962 276" class="dash"/><text x="860" y="306" class="label">&lt;&lt;include&gt;&gt;</text>
  <path d="M920 350 C740 520 540 650 460 695" class="dash"/><text x="675" y="548" class="label">&lt;&lt;include&gt;&gt;</text>
  <path d="M560 696 C525 680 485 690 462 705" class="dash"/><text x="500" y="675" class="label">&lt;&lt;include&gt;&gt;</text>
  <path d="M510 326 C585 300 640 282 690 270" class="dash"/><text x="575" y="314" class="label">&lt;&lt;extend&gt;&gt;</text>
</svg>
'@
}

function Build-ErdSvg {
    $entities = @(
        @{n="ROLE"; f=@("id PK","code","name","description")},
        @{n="USER"; f=@("id PK","role_id FK","branch_id FK","full_name","email","phone","status")},
        @{n="BRANCH"; f=@("id PK","name","address","phone","status")},
        @{n="ROOM_TYPE"; f=@("id PK","name","capacity","hourly_rate","status")},
        @{n="ROOM"; f=@("id PK","branch_id FK","room_type_id FK","room_code","name","status")},
        @{n="CUSTOMER"; f=@("id PK","user_id FK","full_name","phone","email")},
        @{n="BOOKING"; f=@("id PK","customer_id FK","branch_id FK","created_by_user_id FK","start_time","end_time","status")},
        @{n="BOOKING_ROOM"; f=@("id PK","booking_id FK","room_id FK","expected_hourly_rate")},
        @{n="ROOM_SESSION"; f=@("id PK","booking_id FK","room_id FK","checked_in/out_by_user_id FK","actual_check_in/out","status")},
        @{n="SERVICE_CATEGORY"; f=@("id PK","name","description","status")},
        @{n="SERVICE_ITEM"; f=@("id PK","category_id FK","branch_id FK","name","price","unit","status")},
        @{n="SERVICE_ORDER"; f=@("id PK","room_session_id FK","created_by_user_id FK","status","total_amount","ordered_at")},
        @{n="SERVICE_ORDER_ITEM"; f=@("id PK","service_order_id FK","service_item_id FK","quantity","unit_price","line_total")},
        @{n="PROMOTION"; f=@("id PK","code","name","discount_type","discount_value","start/end_date","status")},
        @{n="INVOICE"; f=@("id PK","room_session_id FK","promotion_id FK","created_by_user_id FK","room_amount","service_amount","total_amount","paid_amount","status")},
        @{n="PAYMENT"; f=@("id PK","invoice_id FK","paid_by_user_id FK","amount","payment_method","status","transaction_code")}
    )
    $positions = @(
        @{x=40;y=90}, @{x=360;y=90}, @{x=700;y=90}, @{x=1040;y=90},
        @{x=40;y=360}, @{x=360;y=360}, @{x=700;y=360}, @{x=1040;y=360},
        @{x=700;y=650}, @{x=40;y=650}, @{x=360;y=650}, @{x=1040;y=650},
        @{x=1040;y=910}, @{x=40;y=910}, @{x=360;y=910}, @{x=700;y=910}
    )
    $sb = [System.Text.StringBuilder]::new()
    $script:erdBuilder = $sb
    [void]$sb.AppendLine('<svg xmlns="http://www.w3.org/2000/svg" width="1380" height="1210" viewBox="0 0 1380 1210">')
    [void]$sb.AppendLine('<defs><marker id="arr" markerWidth="10" markerHeight="10" refX="9" refY="3" orient="auto"><path d="M0,0 L0,6 L9,3 z" fill="#475569"/></marker><style>.title{font:700 30px Segoe UI,Arial;fill:#0f172a}.box{fill:#ffffff;stroke:#2563eb;stroke-width:1.5;rx:10}.head{fill:#dbeafe}.htext{font:700 15px Segoe UI,Arial;fill:#1e3a8a}.ftext{font:12px Consolas,monospace;fill:#334155}.rel{stroke:#64748b;stroke-width:1.5;fill:none;marker-end:url(#arr)}.rtext{font:11px Segoe UI,Arial;fill:#475569}</style></defs>')
    [void]$sb.AppendLine('<rect width="1380" height="1210" fill="#ffffff"/><text x="690" y="45" class="title" text-anchor="middle">Entity Relationship Diagram - Karaoke Booking &amp; POS</text>')
    $centers = @{}
    for ($i = 0; $i -lt $entities.Count; $i++) {
        $e = $entities[$i]; $pos = $positions[$i]; [int]$x = $pos['x']; [int]$y = $pos['y']; $w = 280; $h = 50 + ($e['f'].Count * 20)
        $centers[$e['n']] = @(($x + ($w / 2)), ($y + ($h / 2)))
        [void]$sb.AppendLine("<rect x='$x' y='$y' width='$w' height='$h' class='box'/>")
        [void]$sb.AppendLine("<rect x='$x' y='$y' width='$w' height='34' class='head'/>")
        [void]$sb.AppendLine("<text x='$($x + 14)' y='$($y + 23)' class='htext'>$($e['n'])</text>")
        $fy = $y + 56
        foreach ($f in $e['f']) {
            [void]$sb.AppendLine("<text x='$($x + 14)' y='$fy' class='ftext'>$(Enc $f)</text>")
            $fy += 20
        }
    }
    function Rel($a,$b,$label) {
        $ca = $centers[$a]; $cb = $centers[$b]
        $x1 = [int]$ca[0]; $y1 = [int]$ca[1]; $x2 = [int]$cb[0]; $y2 = [int]$cb[1]
        $mx = [int](($x1 + $x2) / 2); $my = [int](($y1 + $y2) / 2)
        [void]$script:erdBuilder.AppendLine("<path d='M$x1 $y1 L$x2 $y2' class='rel'/>")
        [void]$script:erdBuilder.AppendLine("<text x='$mx' y='$($my - 5)' class='rtext' text-anchor='middle'>$(Enc $label)</text>")
    }
    Rel "ROLE" "USER" "1 - N has"
    Rel "BRANCH" "USER" "1 - N assigns"
    Rel "BRANCH" "ROOM" "1 - N has"
    Rel "ROOM_TYPE" "ROOM" "1 - N classifies"
    Rel "USER" "CUSTOMER" "1 - 0..1 maps to"
    Rel "CUSTOMER" "BOOKING" "1 - N makes"
    Rel "BRANCH" "BOOKING" "1 - N receives"
    Rel "BOOKING" "BOOKING_ROOM" "1 - N contains"
    Rel "ROOM" "BOOKING_ROOM" "1 - N reserved"
    Rel "BOOKING" "ROOM_SESSION" "1 - N creates"
    Rel "ROOM" "ROOM_SESSION" "1 - N used in"
    Rel "SERVICE_CATEGORY" "SERVICE_ITEM" "1 - N groups"
    Rel "BRANCH" "SERVICE_ITEM" "1 - N sells"
    Rel "ROOM_SESSION" "SERVICE_ORDER" "1 - N has"
    Rel "SERVICE_ORDER" "SERVICE_ORDER_ITEM" "1 - N contains"
    Rel "SERVICE_ITEM" "SERVICE_ORDER_ITEM" "1 - N ordered as"
    Rel "ROOM_SESSION" "INVOICE" "1 - 0..1 billed by"
    Rel "PROMOTION" "INVOICE" "1 - N applies"
    Rel "INVOICE" "PAYMENT" "1 - N paid by"
    [void]$sb.AppendLine('</svg>')
    $sb.ToString()
}

$useCaseSvg = Join-Path $assetPath "use-case-diagram.svg"
$erdSvg = Join-Path $assetPath "erd-diagram.svg"
$useCasePng = Join-Path $assetPath "use-case-diagram.png"
$erdPng = Join-Path $assetPath "erd-diagram.png"
[System.IO.File]::WriteAllText($useCaseSvg, (Build-UseCaseSvg), [System.Text.UTF8Encoding]::new($false))
[System.IO.File]::WriteAllText($erdSvg, (Build-ErdSvg), [System.Text.UTF8Encoding]::new($false))

function Export-PngFromSvg([string]$svgFile, [string]$pngFile, [int]$width, [int]$height) {
    $edge = "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
    if (-not (Test-Path $edge)) { return $false }
    $wrapper = [System.IO.Path]::ChangeExtension($pngFile, ".html")
    $svgUri = (New-Object System.Uri($svgFile)).AbsoluteUri
    $wrapperHtml = "<!doctype html><html><head><meta charset='utf-8'><style>html,body{margin:0;background:white;width:${width}px;height:${height}px;overflow:hidden}img{display:block;width:${width}px;height:${height}px}</style></head><body><img src='$svgUri'></body></html>"
    [System.IO.File]::WriteAllText($wrapper, $wrapperHtml, [System.Text.UTF8Encoding]::new($false))
    $wrapperUri = (New-Object System.Uri($wrapper)).AbsoluteUri
    Start-Process -FilePath $edge -ArgumentList @("--headless", "--disable-gpu", "--screenshot=$pngFile", "--window-size=$width,$height", $wrapperUri) -Wait -WindowStyle Hidden
    return (Test-Path $pngFile)
}

[void](Export-PngFromSvg $useCaseSvg $useCasePng 1500 980)
[void](Export-PngFromSvg $erdSvg $erdPng 1380 1210)

$lines = [System.IO.File]::ReadAllLines((Join-Path $root $Source), [System.Text.Encoding]::UTF8)
$html = [System.Collections.Generic.List[string]]::new()
$table = [System.Collections.Generic.List[string]]::new()
$para = [System.Collections.Generic.List[string]]::new()
$diagramIndex = 0
$inMermaid = $false

function Flush-Para {
    if ($script:para.Count -gt 0) {
        $script:html.Add("<p>$(InlineMd (($script:para -join ' ').Trim()))</p>")
        $script:para.Clear()
    }
}

foreach ($line in $lines) {
    if ($inMermaid) {
        if ($line.Trim() -eq '```') {
            $inMermaid = $false
            $diagramIndex++
            if ($diagramIndex -eq 1) {
                $html.Add('<figure class="diagram"><img src="assets/use-case-diagram.png" alt="Use Case Diagram"/><figcaption>Figure 1. Use Case Diagram - Karaoke Booking &amp; POS.</figcaption></figure>')
            } else {
                $html.Add('<figure class="diagram page-break-before"><img src="assets/erd-diagram.png" alt="Entity Relationship Diagram"/><figcaption>Figure 2. Entity Relationship Diagram - Karaoke Booking &amp; POS.</figcaption></figure>')
            }
        }
        continue
    }
    if ($line.Trim() -eq '```mermaid') {
        Flush-Para
        Add-TableHtml $html $table
        $table.Clear()
        $inMermaid = $true
        continue
    }
    if (($line.Trim() -like "Ghi*Mermaid*") -or ($line.Trim() -like "Ghi*render*")) { continue }
    if ($line.Trim() -match '^\|') {
        Flush-Para
        $table.Add($line)
        continue
    }
    Add-TableHtml $html $table
    $table.Clear()
    if ([string]::IsNullOrWhiteSpace($line)) {
        Flush-Para
        continue
    }
    if ($line -match '^(#{1,6})\s+(.+)$') {
        Flush-Para
        $level = $Matches[1].Length
        $text = InlineMd $Matches[2]
        if ($level -eq 1) {
            $html.Add("<section class='cover'><h1>$text</h1><p class='subtitle'>System Design &amp; Software Requirements Specification</p><p class='meta'>Karaoke Booking &amp; POS - Spring Boot RESTful API</p></section>")
        } else {
            $html.Add("<h$level>$text</h$level>")
        }
        continue
    }
    if ($line.TrimStart() -match '^- (.+)$') {
        Flush-Para
        $html.Add("<ul><li>$(InlineMd $Matches[1])</li></ul>")
        continue
    }
    $para.Add($line.Trim())
}
Flush-Para
Add-TableHtml $html $table

$css = @'
@page { size: A4; margin: 16mm 13mm 18mm 13mm; }
* { box-sizing: border-box; }
body { font-family: "Segoe UI", Arial, sans-serif; color: #172033; line-height: 1.48; font-size: 10.5pt; margin: 0; background: #fff; }
.cover { min-height: 92vh; display: flex; flex-direction: column; justify-content: center; border-bottom: 5px solid #2563eb; margin-bottom: 18mm; }
h1 { font-size: 34pt; line-height: 1.1; color: #0f172a; margin: 0 0 14px; }
.subtitle { font-size: 17pt; color: #1d4ed8; font-weight: 700; margin: 0 0 10px; }
.meta { color: #475569; font-size: 12pt; }
h2 { break-before: auto; margin: 22px 0 10px; padding-bottom: 5px; border-bottom: 1px solid #cbd5e1; color: #12305f; font-size: 17pt; }
h3 { margin: 18px 0 8px; color: #1e3a8a; font-size: 13.2pt; }
p { margin: 6px 0 9px; }
ul { margin: 4px 0 7px 20px; padding: 0; }
li { margin: 2px 0; }
table { width: 100%; border-collapse: collapse; margin: 10px 0 15px; page-break-inside: auto; font-size: 8.4pt; }
thead { display: table-header-group; }
tr { page-break-inside: avoid; }
th { background: #eaf1ff; color: #0f2e65; font-weight: 700; }
th, td { border: 1px solid #cbd5e1; padding: 5px 6px; vertical-align: top; }
code { font-family: Consolas, monospace; background: #eef2ff; padding: 1px 4px; border-radius: 4px; color: #1e3a8a; }
.diagram { margin: 14px 0 20px; text-align: center; page-break-inside: avoid; }
.diagram img { max-width: 100%; height: auto; border: 1px solid #cbd5e1; border-radius: 8px; padding: 8px; }
.diagram figcaption { color: #475569; font-size: 9.5pt; margin-top: 6px; }
.page-break-before { break-before: page; }
'@

$document = @"
<!doctype html>
<html lang="vi">
<head>
  <meta charset="utf-8"/>
  <title>System Design SRS - Karaoke Booking & POS</title>
  <style>$css</style>
</head>
<body>
$($html -join "`n")
</body>
</html>
"@

$htmlFile = Join-Path $outPath "System_Design_SRS.html"
$pdfFile = Join-Path $outPath "System_Design_SRS.pdf"
$docxFile = Join-Path $outPath "System_Design_SRS.docx"
[System.IO.File]::WriteAllText($htmlFile, $document, [System.Text.UTF8Encoding]::new($false))

$edge = "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
if (Test-Path $edge) {
    $htmlUri = (New-Object System.Uri($htmlFile)).AbsoluteUri
    Start-Process -FilePath $edge -ArgumentList @("--headless", "--disable-gpu", "--print-to-pdf=$pdfFile", "--no-pdf-header-footer", $htmlUri) -Wait -WindowStyle Hidden
}

$wordPath = "C:\Program Files\Microsoft Office\root\Office16\WINWORD.EXE"
if (Test-Path $wordPath) {
    try {
        $word = New-Object -ComObject Word.Application
        $word.Visible = $false
        $doc = $word.Documents.Open($htmlFile)
        $doc.SaveAs2($docxFile, 16)
        $doc.Close()
        $word.Quit()
    } catch {
        if ($null -ne $word) { $word.Quit() }
        Write-Warning "Could not export DOCX via Word COM: $($_.Exception.Message)"
    }
}

Write-Host "HTML: $htmlFile"
if (Test-Path $pdfFile) { Write-Host "PDF:  $pdfFile" }
if (Test-Path $docxFile) { Write-Host "DOCX: $docxFile" }
