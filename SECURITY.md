# Security Guide - API Key Configuration

## ⚠️ Important Security Notice

**Never commit your OpenAI API key to version control!**

## Setup Instructions

### Option 1: Environment Variable (Recommended)

Set the API key as an environment variable:

**Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY = "your-actual-api-key-here"
```

**Windows (CMD):**
```cmd
set OPENAI_API_KEY=your-actual-api-key-here
```

**Linux/Mac:**
```bash
export OPENAI_API_KEY=your-actual-api-key-here
```

### Option 2: Local Properties File

1. Copy the example file:
   ```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
   ```

2. Edit `src/main/resources/application.properties` and replace `YOUR_OPENAI_API_KEY_HERE` with your actual API key.

3. **Important:** The `application.properties` file is in `.gitignore` and will NOT be committed to Git.

## Current Configuration

The application is configured to:
- Read API key from environment variable `OPENAI_API_KEY` first
- Fall back to `application.properties` if environment variable is not set
- Never commit `application.properties` to Git (it's in `.gitignore`)

## If You Already Committed the Key

If you've already committed the API key:

1. **Remove it from Git history:**
   ```bash
   git filter-branch --force --index-filter \
     "git rm --cached --ignore-unmatch src/main/resources/application.properties target/classes/application.properties" \
     --prune-empty --tag-name-filter cat -- --all
   ```

2. **Or use BFG Repo-Cleaner:**
   ```bash
   bfg --delete-files application.properties
   ```

3. **Force push (be careful!):**
   ```bash
   git push origin --force --all
   ```

4. **Rotate your API key** on OpenAI's website to invalidate the exposed key.

## Best Practices

- ✅ Use environment variables for API keys
- ✅ Keep `application.properties` in `.gitignore`
- ✅ Use `application.properties.example` as a template
- ✅ Rotate keys if accidentally exposed
- ❌ Never commit API keys to Git
- ❌ Never share API keys in screenshots or documentation

