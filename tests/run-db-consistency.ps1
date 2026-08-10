param(
  [string]$HostName = 'localhost',
  [string]$User = 'root',
  [string]$Password = '123456',
  [string]$Database = 'skillon'
)

$ErrorActionPreference = 'Continue'
$mysql = 'mysql.exe'
$sql = @"
SET sql_mode='ANSI_QUOTES';
SELECT 'orphan_orders', COUNT(*) FROM "order" o LEFT JOIN user u ON u.id=o.user_id WHERE u.id IS NULL;
SELECT 'orphan_order_merchants', COUNT(*) FROM "order" o LEFT JOIN merchant m ON m.id=o.merchant_id WHERE m.id IS NULL;
SELECT 'orphan_order_services', COUNT(*) FROM "order" o LEFT JOIN service s ON s.id=o.service_id WHERE s.id IS NULL;
SELECT 'invalid_order_status', COUNT(*) FROM "order" WHERE status NOT BETWEEN 0 AND 9;
SELECT 'negative_order_price', COUNT(*) FROM "order" WHERE price < 0;
SELECT 'invalid_order_deleted_flag', COUNT(*) FROM "order" WHERE is_deleted NOT IN (0, 1);
SELECT 'refund_order_mismatch', COUNT(*) FROM refund r JOIN "order" o ON o.id=r.order_id WHERE r.user_id<>o.user_id;
SELECT 'orphan_refunds', COUNT(*) FROM refund r LEFT JOIN "order" o ON o.id=r.order_id LEFT JOIN user u ON u.id=r.user_id WHERE o.id IS NULL OR u.id IS NULL;
SELECT 'invalid_refund_status', COUNT(*) FROM refund WHERE status NOT BETWEEN 0 AND 2;
SELECT 'orphan_transactions', COUNT(*) FROM "transaction" t LEFT JOIN "order" o ON o.id=t.order_id WHERE o.id IS NULL;
SELECT 'invalid_transaction_status', COUNT(*) FROM "transaction" WHERE transaction_status NOT BETWEEN 0 AND 2;
SELECT 'withdrawal_negative', COUNT(*) FROM withdrawal_apply WHERE amount <= 0;
SELECT 'orphan_withdrawals', COUNT(*) FROM withdrawal_apply w LEFT JOIN merchant m ON m.id=w.merchant_id WHERE m.id IS NULL;
SELECT 'invalid_withdrawal_status', COUNT(*) FROM withdrawal_apply WHERE status NOT BETWEEN 0 AND 3;
SELECT 'merchant_balance_negative', COUNT(*) FROM merchant_balance WHERE balance < 0 OR frozen_amount < 0;
SELECT 'orphan_merchant_balance', COUNT(*) FROM merchant_balance b LEFT JOIN merchant m ON m.id=b.merchant_id WHERE m.id IS NULL;
SELECT 'invalid_user_role', COUNT(*) FROM user WHERE role NOT BETWEEN 0 AND 2;
SELECT 'invalid_user_status', COUNT(*) FROM user WHERE status NOT IN (0, 1);
SELECT 'invalid_merchant_status', COUNT(*) FROM merchant WHERE status NOT BETWEEN 0 AND 2;
SELECT 'invalid_service_status', COUNT(*) FROM service WHERE status NOT BETWEEN 0 AND 3;
SELECT 'negative_service_values', COUNT(*) FROM service WHERE price < 0 OR duration <= 0 OR stock < 0 OR view_count < 0 OR order_count < 0 OR rating_count < 0;
SELECT 'invalid_limited_service_stock', COUNT(*) FROM service WHERE is_limited = 1 AND (stock IS NULL OR stock < 0);
SELECT 'invalid_rating_range', (
  (SELECT COUNT(*) FROM user WHERE rating < 0 OR rating > 5)
  + (SELECT COUNT(*) FROM merchant WHERE rating < 0 OR rating > 5)
  + (SELECT COUNT(*) FROM service WHERE rating < 0 OR rating > 5)
);
"@

$raw = $sql | & $mysql --protocol=TCP --host=$HostName --port=3306 --user=$User --password=$Password --database=$Database --batch --skip-column-names 2>&1
if ($LASTEXITCODE -ne 0) { throw ($raw -join [Environment]::NewLine) }
$failed = 0
foreach ($line in $raw) {
  if ([string]::IsNullOrWhiteSpace($line) -or $line -like '*Warning*') { continue }
  $parts = $line -split "`t"
  $ok = ([int]$parts[1] -eq 0)
  if ($ok) { Write-Host "PASS $($parts[0])" -ForegroundColor Green }
  else { Write-Host "FAIL $($parts[0]): $($parts[1])" -ForegroundColor Red; $failed++ }
}
if ($failed -gt 0) { exit 1 }
