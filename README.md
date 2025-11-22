# Deva — Healthcare Chatbot

**Motto: Patients First**

Deva is an empathetic healthcare chatbot that interacts with patients, collects symptom information, assesses severity, and guides them appropriately. In emergency cases, it also shows the nearest hospitals.

## 🎯 Core Principle

Empathetic, clear, and concise triage guidance **without providing medical diagnosis or treatment**.

## 🏗️ Architecture

- **Backend**: Java Spring Boot (REST API)
- **Frontend**: React (Chat UI)
- **AI Integration**: OpenAI API (GPT-4o-mini)
- **Location Services**: Static hospital list (can be extended with Google Places API)

## 📋 Features

1. **Time-based Greeting**: Greets patients based on current time of day
2. **Symptom Collection**: Asks patients to describe symptoms empathetically
3. **Severity Assessment**: 1-10 scale rating system
   - 1-3 → Minor
   - 4-5 → Major
   - 6-7 → High
   - 8-10 → Emergency
4. **Triage Guidance**: Provides appropriate guidance based on severity
5. **Hospital Lookup**: Shows nearby hospitals for emergency cases (7-10)

## 🚀 Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Node.js and npm (for frontend, optional - can use static files)
- Modern web browser

### Backend Setup

1. **Navigate to project root**:
   ```bash
   cd C:\Users\soma\Desktop\ALL_Documents\Deva
   ```

2. **Configure API Key** (REQUIRED):
   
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
   
   **⚠️ IMPORTANT:** Never commit `application.properties` with real API keys! It's in `.gitignore`.

3. **Build the project**:
   ```bash
   mvn clean package
   ```

4. **Run the backend**:
   ```bash
   mvn spring-boot:run
   ```

   The backend will start on `http://localhost:8080`
   
   **Windows (PowerShell)**:
   ```powershell
   $env:OPENAI_API_KEY = "your-key-here"
   mvn spring-boot:run
   ```
   
   **Windows (CMD)**:
   ```cmd
   set OPENAI_API_KEY=your-key-here
   mvn spring-boot:run
   ```
   
   **Linux/Mac**:
   ```bash
   export OPENAI_API_KEY=your-key-here
   mvn spring-boot:run
   ```

### Frontend Setup

The frontend is a simple React app that can be run in two ways:

#### Option 1: Direct HTML (Easiest)

1. Simply open `frontend/index.html` in a modern web browser
2. The React libraries are loaded from CDN
3. Make sure the backend is running on `http://localhost:8080`

#### Option 2: Local Server (Recommended for Development)

1. **Install a simple HTTP server** (if not already installed):
   ```bash
   npm install -g http-server
   ```

2. **Navigate to frontend directory**:
   ```bash
   cd frontend
   ```

3. **Start the server**:
   ```bash
   http-server -p 3000 -c-1
   ```

4. **Open in browser**:
   Navigate to `http://localhost:3000`

## 🧪 Testing the Application

### 1. Start the Backend

```bash
mvn spring-boot:run
```

You should see:
```
Started DevaApplication in X.XXX seconds
```

### 2. Open the Frontend

Open `frontend/index.html` in your browser or use a local server.

### 3. Test Flow

1. **Initial Greeting**: The app will greet you based on the time of day
2. **Describe Symptoms**: Type something like "I have chest pain"
3. **Rate Severity**: When prompted, click a number from 1-10
4. **View Response**: 
   - For severity 1-6: You'll get guidance
   - For severity 7-10: You'll see nearby hospitals

### Example Test Conversation

```
Deva: Good morning! I'm Deva, your healthcare assistant. My motto is 'Patients First.' Can you describe the symptoms you are experiencing?

You: I have chest pain

Deva: [AI response asking about severity]

You: [Click 9 on severity scale]

Deva: This sounds like an emergency. Please go to the nearest hospital immediately.
      Here are nearby hospitals:
      - Apollo Hospitals, Health City, Arilova, Visakhapatnam — 📞 +91-0891-2727777
      - SevenHills Hospital, Rockdale Layout, Visakhapatnam — 📞 +91-0891-6616666
      - Care Hospitals, Ram Nagar, Visakhapatnam — 📞 +91-0891-3066666
```

## 📡 API Endpoints

### POST `/api/message`

Send a message to the chatbot.

**Request Body**:
```json
{
  "sessionId": "unique-session-id",
  "message": "I have chest pain",
  "geo": {
    "lat": 17.6868,
    "lon": 83.2185
  }
}
```

**Response**:
```json
{
  "reply": "I understand you're experiencing chest pain. On a scale of 1-10, how severe is it?",
  "category": null,
  "extra": null
}
```

### POST `/api/severity`

Submit severity rating.

**Request Body**:
```json
{
  "rating": 9,
  "geoLat": 17.6868,
  "geoLon": 83.2185
}
```

**Response** (for emergency):
```json
{
  "reply": "This sounds like an emergency. Please go to the nearest hospital immediately.",
  "category": "Emergency",
  "extra": [
    {
      "name": "Apollo Hospitals",
      "address": "Health City, Arilova, Visakhapatnam",
      "phone": "+91-0891-2727777",
      "distanceMeters": 0
    }
  ]
}
```

## 🔧 Configuration

### Backend Configuration

Edit `src/main/resources/application.properties`:

```properties
server.port=8080
spring.application.name=deva-backend
```

### OpenAI Configuration

The OpenAI API key is configured in `OpenAIService.java`. You can override it using environment variables:

- `OPENAI_API_KEY`: Your OpenAI API key
- `OPENAI_API_URL`: API endpoint (default: https://api.openai.com/v1/chat/completions)
- `OPENAI_MODEL`: Model to use (default: gpt-4o-mini)

## 🏥 Hospital Data

Currently, the application uses a static list of hospitals in Visakhapatnam. To integrate with Google Places API:

1. Get a Google Places API key
2. Update `PlacesService.java` to make API calls
3. Add the API key to `application.properties` or environment variables

## 🐳 Docker Deployment (Optional)

### Build Docker Image

```bash
docker build -t deva-backend .
```

### Run Container

```bash
docker run -p 8080:8080 -e OPENAI_API_KEY=your-key deva-backend
```

## 📝 Project Structure

```
Deva/
├── src/
│   └── main/
│       ├── java/com/deva/
│       │   ├── config/
│       │   │   └── CorsConfig.java          # CORS configuration
│       │   ├── controller/
│       │   │   └── ChatController.java      # REST endpoints
│       │   ├── model/
│       │   │   ├── ApiResponse.java         # API response model
│       │   │   ├── Hospital.java            # Hospital model
│       │   │   ├── MessageRequest.java      # Message request model
│       │   │   └── SeverityRequest.java     # Severity request model
│       │   ├── service/
│       │   │   ├── OpenAIService.java       # OpenAI integration
│       │   │   └── PlacesService.java       # Hospital lookup service
│       │   └── DevaApplication.java          # Spring Boot main class
│       └── resources/
│           ├── application.properties        # Application config
│           └── openai_prompt.txt             # Master prompt (reference)
├── frontend/
│   ├── index.html                            # HTML entry point
│   ├── app.js                                # React application
│   └── style.css                             # Styling
├── pom.xml                                   # Maven configuration
└── README.md                                 # This file
```

## 🔒 Security Notes

⚠️ **IMPORTANT**: 
- The OpenAI API key is currently hardcoded in the service class for testing purposes
- **For production**, always use environment variables or a secrets manager
- Never commit API keys to version control
- Consider implementing rate limiting and authentication for production use

## 🐛 Troubleshooting

### Backend won't start

1. Check Java version: `java -version` (should be 17+)
2. Check Maven: `mvn -version`
3. Check if port 8080 is available
4. Review error logs in console

### Frontend can't connect to backend

1. Ensure backend is running on `http://localhost:8080`
2. Check browser console for CORS errors
3. Verify the API endpoint URLs in `app.js`

### OpenAI API errors

1. Verify API key is correct
2. Check your OpenAI account has credits
3. Review API response in backend logs

## 📚 Master Prompt

The system uses a comprehensive prompt that defines Deva's behavior. See `src/main/resources/openai_prompt.txt` for reference, or check the `MASTER_PROMPT` constant in `OpenAIService.java`.

## 🤝 Contributing

This is a test-ready MVP. For production use, consider:

- Adding authentication and authorization
- Implementing proper session management
- Adding database for conversation history
- Integrating real hospital lookup APIs
- Adding unit and integration tests
- Implementing proper error handling and logging
- Adding monitoring and analytics

## 📄 License

This project is provided as-is for testing and development purposes.

## 🆘 Support

For issues or questions, please check:
1. Backend logs in console
2. Browser developer console (F12)
3. Network tab for API calls

---

**Remember**: Deva provides triage guidance only. It does not provide medical diagnosis or treatment. Always consult healthcare professionals for medical advice.
"# Deva" 
"# Deva" 
