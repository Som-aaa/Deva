# Quick Start Guide - Deva Healthcare Chatbot

## 🚀 Get Running in 3 Steps

### Step 1: Start Backend (Terminal 1)

```bash
# Navigate to project directory
cd C:\Users\soma\Desktop\ALL_Documents\Deva

# Run backend (choose one method)
# Method 1: Use script
run-backend.bat    # Windows
# OR
./run-backend.sh   # Linux/Mac

# Method 2: Direct Maven command
mvn spring-boot:run
```

**Wait for:** `Started DevaApplication in X.XXX seconds`

✅ Backend is now running on `http://localhost:8080`

---

### Step 2: Open Frontend (Browser)

**Option A: Direct File**
- Simply double-click `frontend/index.html`
- Or right-click → Open with → Your browser

**Option B: Local Server (Recommended)**
```bash
cd frontend

# Using Python
python -m http.server 3000

# OR using Node.js
npx http-server -p 3000 -c-1
```
Then open: `http://localhost:3000`

---

### Step 3: Test It!

1. **You'll see a greeting** based on the time of day
2. **Type a symptom**: e.g., "I have chest pain"
3. **AI responds** asking about severity
4. **Click a severity number** (1-10)
5. **See guidance** or hospitals (if emergency)

---

## ✅ Success Indicators

- ✅ Backend console shows: `Started DevaApplication`
- ✅ Frontend shows greeting message
- ✅ You can type and send messages
- ✅ Severity buttons appear when prompted
- ✅ Hospitals show for emergency cases (8-10)

---

## 🐛 Quick Troubleshooting

**Backend won't start?**
- Check Java: `java -version` (need 17+)
- Check port 8080 is free
- Check Maven: `mvn -version`

**Frontend shows errors?**
- Make sure backend is running
- Check browser console (F12)
- Verify you're using a modern browser

**No AI responses?**
- Check backend console for errors
- Verify OpenAI API key is valid
- Check your internet connection

---

## 📝 Example Test

```
You: I have severe chest pain
Deva: [AI asks about severity]
You: [Click 9]
Deva: This sounds like an emergency. Please go to the nearest hospital immediately.
      Here are nearby hospitals:
      - Apollo Hospitals, Health City, Arilova, Visakhapatnam — 📞 +91-0891-2727777
      ...
```

---

**That's it! You're ready to test Deva! 🎉**

For more details, see `README.md` or `TESTING.md`

