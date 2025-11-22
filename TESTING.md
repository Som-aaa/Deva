# Testing Guide for Deva

## Quick Test Steps

### 1. Start Backend

**Windows:**
```cmd
run-backend.bat
```

**Linux/Mac:**
```bash
chmod +x run-backend.sh
./run-backend.sh
```

**Or manually:**
```bash
mvn spring-boot:run
```

Wait for: `Started DevaApplication in X.XXX seconds`

### 2. Open Frontend

Open `frontend/index.html` in your browser, or use a local server:

```bash
cd frontend
# Using Python
python -m http.server 3000

# Or using Node.js http-server
npx http-server -p 3000 -c-1
```

Then navigate to `http://localhost:3000`

### 3. Test Scenarios

#### Test 1: Basic Conversation Flow

1. App should greet you based on time of day
2. Type: "I have a headache"
3. AI should respond asking about severity
4. Click severity button (e.g., 3)
5. Should receive guidance based on severity

#### Test 2: Emergency Scenario

1. Type: "I have severe chest pain"
2. AI responds
3. Click severity: **9** (Emergency)
4. Should see:
   - Emergency guidance message
   - List of nearby hospitals with addresses and phone numbers

#### Test 3: Severity Categories

Test each severity range:
- **1-3 (Minor)**: Should suggest monitoring
- **4-5 (Major)**: Should suggest consulting doctor soon
- **6-7 (High)**: Should advise scheduling appointment quickly
- **8-10 (Emergency)**: Should show hospitals

### 4. API Testing (Using curl or Postman)

#### Test Message Endpoint

```bash
curl -X POST http://localhost:8080/api/message \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "test-123",
    "message": "I have a fever",
    "geo": {"lat": 17.6868, "lon": 83.2185}
  }'
```

Expected: JSON response with `reply` field containing AI response

#### Test Severity Endpoint

```bash
curl -X POST http://localhost:8080/api/severity \
  -H "Content-Type: application/json" \
  -d '{
    "rating": 9,
    "geoLat": 17.6868,
    "geoLon": 83.2185
  }'
```

Expected: JSON response with:
- `reply`: Guidance message
- `category`: "Emergency"
- `extra`: Array of hospital objects

### 5. Verify Features

✅ **Time-based Greeting**: Check greeting matches current time
✅ **Symptom Collection**: AI asks about symptoms
✅ **Severity Scale**: Buttons 1-10 appear when prompted
✅ **Severity Categories**: Correct guidance for each range
✅ **Hospital List**: Appears for emergency cases (7-10)
✅ **CORS**: Frontend can communicate with backend
✅ **Error Handling**: Graceful error messages

### 6. Common Issues

**Backend won't start:**
- Check Java version: `java -version` (need 17+)
- Check port 8080 is free
- Check Maven is installed: `mvn -version`

**Frontend can't connect:**
- Verify backend is running on port 8080
- Check browser console (F12) for errors
- Verify CORS is enabled (should be automatic)

**OpenAI API errors:**
- Check API key is valid
- Verify account has credits
- Check network connection

**No response from AI:**
- Check backend console logs
- Verify OpenAI API key is set
- Check API response in network tab

### 7. Expected Behavior

- **Greeting**: Changes based on time (Morning/Afternoon/Evening/Night)
- **AI Responses**: Empathetic, concise, no medical diagnosis
- **Severity Buttons**: Color-coded (green=minor, orange=major, red=high/emergency)
- **Hospital Cards**: Show name, address, phone, distance (if available)
- **UI**: Modern, responsive, smooth animations

### 8. Performance Checks

- Backend starts in < 10 seconds
- API responses < 3 seconds (depends on OpenAI)
- Frontend loads instantly
- Chat messages appear smoothly

---

**Note**: This is a test-ready MVP. For production, add authentication, database, logging, and monitoring.

