# Quick Fix for GitHub Push Protection

GitHub is blocking your push because the API key is in commit `57cbeca`. Here are your options:

## Option 1: Use GitHub's Unblock Link (Easiest - Temporary)

1. Click this link from the error message:
   ```
   https://github.com/Som-aaa/Deva/security/secret-scanning/unblock-secret/35qkI87Io8xANt3lIMFGfTYJaJD
   ```

2. This will allow you to push once, but the key is still in history.

3. After pushing, follow Option 2 to properly clean it.

## Option 2: Clean Git History (Recommended)

### Method A: Using PowerShell Script

1. Run the provided script:
   ```powershell
   .\fix-git-history.ps1
   ```

2. Then force push:
   ```powershell
   git push origin --force --all
   ```

### Method B: Manual Commands

```powershell
# Suppress warning
$env:FILTER_BRANCH_SQUELCH_WARNING = "1"

# Remove target/ from all commits
git filter-branch --force --index-filter "git rm -rf --cached --ignore-unmatch target/" --prune-empty --tag-name-filter cat -- --all

# Clean up
git for-each-ref --format="delete %(refname)" refs/original | git update-ref --stdin
git reflog expire --expire=now --all
git gc --prune=now --aggressive

# Force push
git push origin --force --all
```

## Option 3: Start Fresh (If you don't care about history)

If you don't need the commit history:

```powershell
# Create orphan branch (no history)
git checkout --orphan new-main
git add .
git commit -m "Initial commit - Deva Healthcare Chatbot"
git branch -D main
git branch -m main
git push -f origin main
```

## ⚠️ IMPORTANT: Rotate Your API Key

After fixing, **immediately**:
1. Go to https://platform.openai.com/api-keys
2. Delete the exposed API key
3. Create a new one
4. Update your local environment variable or `application.properties`

## After Fixing

Set your API key locally:

**Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY = "your-new-api-key-here"
```

Then run:
```powershell
mvn spring-boot:run
```

---

**Recommendation:** Use Option 1 to push now, then Option 2 to properly clean the history.

