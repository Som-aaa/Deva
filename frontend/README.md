# Deva Frontend

This is a simple React frontend that loads React from CDN. **No npm or build process required!**

## 🚀 Quick Start

### Method 1: Direct File (Easiest)

Simply **double-click `index.html`** or open it in your browser:
- Right-click `index.html` → Open with → Your browser
- Or drag and drop `index.html` into your browser

**Note**: Make sure the backend is running on `http://localhost:8080` first!

### Method 2: Simple HTTP Server (Recommended for Development)

If you want to use a local server (helps with CORS and debugging):

**Using Python:**
```bash
# Python 3
python -m http.server 3000

# Python 2
python -m SimpleHTTPServer 3000
```

**Using Node.js http-server:**
```bash
# Install globally (one time)
npm install -g http-server

# Run server
cd frontend
http-server -p 3000 -c-1
```

Then open: `http://localhost:3000`

**Using PHP:**
```bash
php -S localhost:3000
```

## 📁 Files

- `index.html` - Main HTML file (loads React from CDN)
- `app.js` - React application code
- `style.css` - Styling

## ⚠️ Important

1. **Backend must be running** on `http://localhost:8080`
2. **No npm install needed** - React is loaded from CDN
3. **No build process** - Just open the HTML file!

## 🔧 Troubleshooting

**Can't connect to backend?**
- Make sure backend is running: `mvn spring-boot:run`
- Check backend is on port 8080
- Open browser console (F12) to see errors

**CORS errors?**
- Use a simple HTTP server instead of opening file directly
- Or check `CorsConfig.java` in backend

---

**Remember**: This frontend is designed to work without any build tools. Just open `index.html` in your browser!
