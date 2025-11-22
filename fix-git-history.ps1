# PowerShell script to remove API key from Git history
# Run this script to clean up the Git history

Write-Host "Removing target/ directory from Git history..." -ForegroundColor Yellow

# Set environment variable to suppress warning
$env:FILTER_BRANCH_SQUELCH_WARNING = "1"

# Remove target/ from all commits
git filter-branch --force --index-filter "git rm -rf --cached --ignore-unmatch target/" --prune-empty --tag-name-filter cat -- --all

Write-Host "`nCleaning up Git references..." -ForegroundColor Yellow
git for-each-ref --format="delete %(refname)" refs/original | git update-ref --stdin
git reflog expire --expire=now --all
git gc --prune=now --aggressive

Write-Host "`nDone! Now you can force push with: git push origin --force --all" -ForegroundColor Green
Write-Host "WARNING: This will rewrite history. Make sure you're the only one working on this repo!" -ForegroundColor Red

