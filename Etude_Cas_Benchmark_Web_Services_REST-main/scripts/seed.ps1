Get-Content (Join-Path $PSScriptRoot 'seed.sql') | docker compose exec -T postgres psql -U benchmark -d benchmark
