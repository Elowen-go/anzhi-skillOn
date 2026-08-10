# Skillon test baseline

Run from the repository root after MySQL, Redis, backend, and frontend are available:

```powershell
mvn.cmd test -f Skillon-backend/pom.xml
powershell -ExecutionPolicy Bypass -File tests/run-api-tests.ps1
powershell -ExecutionPolicy Bypass -File tests/run-db-consistency.ps1
powershell -ExecutionPolicy Bypass -File tests/run-performance.ps1
npm.cmd run build --prefix Skillon-frontend
```

The API script checks authentication, authorization, pagination, and representative admin/merchant/user endpoints. The database script checks referential integrity, status ranges, delete flags, balances, ratings, stock, and other domain invariants without modifying data. The performance script is a local smoke baseline, not a capacity result.

`run-performance.ps1` defaults to 20 requests so it stays below the built-in rate limiter. Use a larger count only if you also add a delay or run against a test build with rate limiting relaxed.

UI automation is currently blocked by the absence of a browser automation runtime in the workspace. It must be added before final acceptance and should cover login, service search, order creation, order status display, and merchant order processing.
