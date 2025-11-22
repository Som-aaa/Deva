# How to Remove API Key from Git History

GitHub detected your API key in the commit history. Follow these steps to fix it:

## Step 1: Remove the API Key from Current Files

The API key has been removed from `application.properties` and it's now in `.gitignore`.

## Step 2: Remove from Git History

Run these commands to remove the API key from Git history:

```bash
# Remove target/ directory from Git tracking
git rm -r --cached target/

# Remove application.properties if it was committed
git rm --cached src/main/resources/application.properties 2>/dev/null || true

# Commit the removal
git commit -m "Remove API key and add .gitignore"

# Force push (WARNING: This rewrites history)
git push origin --force --all
```

## Step 3: Alternative - Use BFG Repo-Cleaner (More Thorough)

If you want to completely remove the key from all history:

1. **Install BFG Repo-Cleaner:**
   - Download from: https://rtyley.github.io/bfg-repo-cleaner/
   - Or use: `brew install bfg` (Mac) or download JAR file

2. **Clone a fresh copy:**
   ```bash
   cd ..
   git clone --mirror https://github.com/Som-aaa/Deva.git Deva.git
   ```

3. **Remove the file:**
   ```bash
   bfg --delete-files application.properties Deva.git
   cd Deva.git
   git reflog expire --expire=now --all
   git gc --prune=now --aggressive
   ```

4. **Push the cleaned repository:**
   ```bash
   git push --force
   ```

## Step 4: Rotate Your API Key (IMPORTANT!)

Since the key was exposed, you should:

1. Go to https://platform.openai.com/api-keys
2. Delete or rotate the exposed API key
3. Create a new API key
4. Update your local `application.properties` or environment variable with the new key

## Step 5: Verify

After cleaning, verify the key is gone:

```bash
# Search for the key in Git history
git log --all --full-history --source -- "**/application.properties"
```

## Quick Fix (If you just want to push now)

If you just want to push without cleaning history (not recommended for production):

1. Use the GitHub link provided in the error to allow the secret temporarily
2. Then follow steps above to properly clean it

**Note:** It's better to clean the history properly to avoid security issues.

