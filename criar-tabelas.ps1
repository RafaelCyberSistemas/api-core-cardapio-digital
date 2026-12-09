$ErrorActionPreference = "Stop"

$env:AWS_ACCESS_KEY_ID     = "local"
$env:AWS_SECRET_ACCESS_KEY = "local"
$env:AWS_DEFAULT_REGION    = "us-east-1"

$endpoint = "http://localhost:8000"
$prefixo  = "dev"

function Nova-Tabela {
    param(
        [string]$Nome,
        [string]$Pk,
        [string]$Sk = $null,
        [string[]]$AtributosExtras = @(),
        [string]$Gsi = $null
    )

    $existentes = aws dynamodb list-tables --endpoint-url $endpoint --output json | ConvertFrom-Json
    if ($existentes.TableNames -contains $Nome) {
        Write-Host "Tabela '$Nome' ja existe. Pulando." -ForegroundColor Yellow
        return
    }

    # Atributos que participam de chaves (todos do tipo String)
    $nomesAttr = @($Pk)
    if ($Sk) { $nomesAttr += $Sk }
    $nomesAttr += $AtributosExtras
    $nomesAttr = $nomesAttr | Select-Object -Unique

    $attrDefs = @($nomesAttr | ForEach-Object { @{ AttributeName = $_; AttributeType = "S" } })

    $keySchema = @(@{ AttributeName = $Pk; KeyType = "HASH" })
    if ($Sk) { $keySchema += @{ AttributeName = $Sk; KeyType = "RANGE" } }

    $params = @{
        TableName            = $Nome
        AttributeDefinitions = $attrDefs
        KeySchema            = $keySchema
        BillingMode          = "PAY_PER_REQUEST"
    }

    if ($Gsi) {
        $params.GlobalSecondaryIndexes = @(
            @{
                IndexName  = "por_estabelecimento"
                KeySchema  = @(
                    @{ AttributeName = "estabelecimento_id"; KeyType = "HASH" },
                    @{ AttributeName = "usuario_id";         KeyType = "RANGE" }
                )
                Projection = @{ ProjectionType = "KEYS_ONLY" }
            }
        )
    }

    # Grava o JSON em arquivo temporario (evita problemas de aspas no PowerShell)
    $arquivo = New-TemporaryFile
    $params | ConvertTo-Json -Depth 10 | Set-Content -Path $arquivo -Encoding ascii

    aws dynamodb create-table --cli-input-json "file://$arquivo" --endpoint-url $endpoint | Out-Null
    Remove-Item $arquivo

    Write-Host "Tabela '$Nome' criada." -ForegroundColor Green
}

Nova-Tabela -Nome "$prefixo-usuarios" -Pk "usuario_id" `
    -AtributosExtras @("estabelecimento_id") -Gsi "por_estabelecimento"

Nova-Tabela -Nome "$prefixo-estabelecimentos" -Pk "estabelecimento_id"
Nova-Tabela -Nome "$prefixo-cardapios"        -Pk "estabelecimento_id"
Nova-Tabela -Nome "$prefixo-produtos"         -Pk "estabelecimento_id" -Sk "produto_id"
Nova-Tabela -Nome "$prefixo-happy_hours"      -Pk "estabelecimento_id"
Nova-Tabela -Nome "$prefixo-precos_happy_hour" -Pk "versao_id" -Sk "produto_id"