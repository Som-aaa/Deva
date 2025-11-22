# Quick Setup Guide

## Prerequisites

- Java 17+
- Maven 3.6+
- OpenAI API Key

## Setup Steps

### 1. Clone the Repository

```bash
git clone https://github.com/Som-aaa/Deva.git
cd Deva
```

### 2. Configure API Key

**Option A: Environment Variable (Recommended)**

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

**Option B: Local Properties File**

1. Copy the example file:
   ```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
   ```

2. Edit `src/main/resources/application.properties` and replace `YOUR_OPENAI_API_KEY_HERE` with your actual API key.

### 3. Build and Run

```bash
mvn clean package
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 4. Open Frontend

Open `frontend/index.html` in your browser, or use a local server:

```bash
cd frontend
python -m http.server 3000
```

Then navigate to `http://localhost:3000`

## Important Notes

- The `application.properties` file is in `.gitignore` and will NOT be committed
- Always use environment variables or local properties file for API keys
- Never commit API keys to Git
- See `SECURITY.md` for more security information

## Troubleshooting

**API Key Error?**
- Make sure you've set the environment variable or created `application.properties`
- Check that the API key is valid and has credits

**Port Already in Use?**
- Change `server.port` in `application.properties` or use: `mvn spring-boot:run -Dserver.port=8081`

