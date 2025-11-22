const e = React.createElement;

function App() {
  const [messages, setMessages] = React.useState([]);
  const [input, setInput] = React.useState('');
  const [severity, setSeverity] = React.useState(null);
  const [geo, setGeo] = React.useState(null);
  const [loading, setLoading] = React.useState(false);
  const [showSeverityScale, setShowSeverityScale] = React.useState(false);
  const [currentSymptom, setCurrentSymptom] = React.useState('');
  const [showAgeInput, setShowAgeInput] = React.useState(false);
  const [patientAge, setPatientAge] = React.useState('');
  const [imageUploading, setImageUploading] = React.useState(false);

  React.useEffect(() => {
    // Greeting based on local time
    const hr = new Date().getHours();
    let greet = "Hello";
    if (hr >= 5 && hr < 11) greet = "Good morning!";
    else if (hr >= 11 && hr < 16) greet = "Good afternoon!";
    else if (hr >= 16 && hr < 21) greet = "Good evening!";
    else greet = "Hello, hope you are doing well tonight.";
    
    pushSystem(greet + " I'm Deva, your healthcare assistant. My motto is 'Patients First.' Can you describe the symptoms you are experiencing? You can also upload an image of a medication tablet/package for detailed information.");

    // Try geolocation
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (pos) => {
          setGeo({ lat: pos.coords.latitude, lon: pos.coords.longitude });
        },
        (err) => {
          console.log("Geolocation not available:", err);
        }
      );
    }
  }, []);

  function pushSystem(text) {
    setMessages(m => [...m, { who: 'deva', text }]);
  }

  async function sendMessage() {
    if (!input.trim() || loading) return;
    
    const userText = input.trim();
    setMessages(m => [...m, { who: 'user', text: userText }]);
    
    // Store symptom if it seems like a symptom (not a number, not too short)
    if (userText.length > 3 && !/^\d+$/.test(userText) && 
        !['yes', 'no', 'ok', 'okay'].includes(userText.toLowerCase())) {
      setCurrentSymptom(userText);
    }
    
    setInput('');
    setLoading(true);
    
    try {
      const res = await fetch('http://localhost:8080/api/message', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ 
          sessionId: 'local-session', 
          message: userText, 
          geo: geo 
        })
      });
      
      if (!res.ok) {
        throw new Error(`HTTP error! status: ${res.status}`);
      }
      
      const data = await res.json();
      const reply = data.reply || data.message || "I'm sorry, I didn't understand that.";
      
      // Check if the reply mentions severity rating or asks for rating
      const lowerReply = reply.toLowerCase();
      const shouldShowSeverity = lowerReply.includes('severity') || 
          lowerReply.includes('scale') || 
          lowerReply.includes('rate') ||
          lowerReply.includes('1-10') ||
          lowerReply.includes('1 to 10') ||
          lowerReply.includes('how severe') ||
          (lowerReply.includes('scale of') && lowerReply.includes('10')) ||
          (lowerReply.includes('rate') && lowerReply.includes('10'));
      
      // Add message with severity scale if needed
      setMessages(m => [...m, { 
        who: 'deva', 
        text: reply,
        showSeverityScale: shouldShowSeverity
      }]);
      
      if (shouldShowSeverity) {
        setShowSeverityScale(true);
      }
    } catch (err) {
      console.error('Error:', err);
      setMessages(m => [...m, { 
        who: 'deva', 
        text: 'I apologize, but I encountered an error. Please check if the backend server is running on http://localhost:8080' 
      }]);
    } finally {
      setLoading(false);
    }
  }

  async function sendSeverity(r) {
    setSeverity(r);
    setMessages(m => [...m, { who: 'user', text: `Severity: ${r}/10` }]);
    setShowSeverityScale(false);
    
    // Remove severity scale from all messages
    setMessages(m => m.map(msg => ({ ...msg, showSeverityScale: false })));
    
    // If medium severity (3-5) or major severity (6-7) and we have a symptom, ask for age
    if ((r >= 3 && r <= 7) && currentSymptom) {
      setShowAgeInput(true);
      // Add a message asking for age with age input inline
      setMessages(m => [...m, { 
        who: 'deva', 
        text: 'For personalized wellness suggestions, please enter your age:',
        showAgeInput: true
      }]);
      setLoading(false);
      return;
    }
    
    // For other severities (1-2 minor, 8-10 emergency) or if no symptom, proceed normally
    await submitSeverityWithAge(r, patientAge ? parseInt(patientAge) : null);
  }
  
  async function submitSeverityWithAge(rating, age) {
    setLoading(true);
    setShowAgeInput(false);
    
    try {
      const res = await fetch('http://localhost:8080/api/severity', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ 
          rating: rating, 
          geoLat: geo?.lat, 
          geoLon: geo?.lon,
          age: age,
          symptom: currentSymptom || ''
        })
      });
      
      if (!res.ok) {
        throw new Error(`HTTP error! status: ${res.status}`);
      }
      
      const data = await res.json();
      const reply = data.reply || data.message || "Thank you for providing the severity rating.";
      
      setMessages(m => [...m, { who: 'deva', text: reply }]);
      
      // If emergency and hospitals are provided
      if (data.extra && Array.isArray(data.extra) && data.extra.length > 0) {
        setMessages(m => [...m, { 
          who: 'deva', 
          text: 'Here are nearby hospitals:', 
          hospitals: data.extra 
        }]);
      }
    } catch (err) {
      console.error('Error:', err);
      setMessages(m => [...m, { 
        who: 'deva', 
        text: 'Error processing severity rating. Please try again.' 
      }]);
    } finally {
      setLoading(false);
      setPatientAge('');
      setShowAgeInput(false);
      // Remove age input from all messages
      setMessages(m => m.map(msg => ({ ...msg, showAgeInput: false })));
    }
  }
  
  function handleAgeSubmit() {
    const age = parseInt(patientAge);
    if (age && age > 0 && age <= 150) {
      // Add age as user message in chat
      setMessages(m => [...m, { who: 'user', text: `Age: ${age} years` }]);
      
      // Remove age input from all messages
      setMessages(m => m.map(msg => ({ ...msg, showAgeInput: false })));
      setShowAgeInput(false);
      submitSeverityWithAge(severity, age);
    } else {
      setMessages(m => [...m, { 
        who: 'deva', 
        text: 'Please enter a valid age (1-150).' 
      }]);
    }
  }
  
  function convertImageToBase64(file) {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = () => {
        // Remove data:image/...;base64, prefix
        const base64 = reader.result.split(',')[1];
        resolve(base64);
      };
      reader.onerror = reject;
      reader.readAsDataURL(file);
    });
  }
  
  async function handleImageUpload(event) {
    const file = event.target.files[0];
    if (!file) return;
    
    // Check if it's an image
    if (!file.type.startsWith('image/')) {
      setMessages(m => [...m, { 
        who: 'deva', 
        text: 'Please upload an image file (JPEG, PNG, etc.)' 
      }]);
      return;
    }
    
    // Check file size (max 10MB)
    if (file.size > 10 * 1024 * 1024) {
      setMessages(m => [...m, { 
        who: 'deva', 
        text: 'Image size should be less than 10MB. Please compress the image and try again.' 
      }]);
      return;
    }
    
    setImageUploading(true);
    
    try {
      // Convert to base64
      const base64 = await convertImageToBase64(file);
      
      // Create image preview URL
      const imageUrl = URL.createObjectURL(file);
      
      // Add image to chat
      setMessages(m => [...m, { 
        who: 'user', 
        text: 'Uploaded medication image',
        imageUrl: imageUrl,
        imageName: file.name
      }]);
      
      // Send to backend for analysis
      const res = await fetch('http://localhost:8080/api/analyze-image', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ 
          sessionId: 'local-session',
          imageBase64: base64
        })
      });
      
      if (!res.ok) {
        throw new Error(`HTTP error! status: ${res.status}`);
      }
      
      const data = await res.json();
      const analysis = data.reply || data.message || "I couldn't analyze the image. Please try again.";
      
      setMessages(m => [...m, { 
        who: 'deva', 
        text: analysis
      }]);
      
    } catch (err) {
      console.error('Error:', err);
      setMessages(m => [...m, { 
        who: 'deva', 
        text: 'Error analyzing image. Please check if the backend server is running and try again.' 
      }]);
    } finally {
      setImageUploading(false);
      // Reset file input
      event.target.value = '';
    }
  }

  return e('div', { className: 'container' },
    e('div', { className: 'header' },
      e('h1', null, '🏥 Deva — Patients First'),
      e('p', { className: 'subtitle' }, 'Your empathetic healthcare triage assistant')
    ),
    e('div', { className: 'chat', id: 'chat-container' },
      messages.map((m, i) => e(Message, { 
        key: i, 
        msg: m, 
        onSeverityClick: sendSeverity,
        onAgeSubmit: handleAgeSubmit,
        patientAge: patientAge,
        setPatientAge: setPatientAge,
        loading: loading
      }))
    ),
    e('div', { className: 'controls' },
      e('label', {
        className: 'image-upload-btn',
        title: 'Upload medication image'
      },
        e('input', {
          type: 'file',
          accept: 'image/*',
          onChange: handleImageUpload,
          disabled: loading || imageUploading,
          style: { display: 'none' },
          id: 'image-upload-input'
        }),
        '📷'
      ),
      e('input', {
        value: input,
        onChange: (e) => setInput(e.target.value),
        placeholder: 'Describe your symptoms...',
        onKeyDown: (ev) => {
          if (ev.key === 'Enter' && !ev.shiftKey) {
            ev.preventDefault();
            sendMessage();
          }
        },
        disabled: loading || imageUploading
      }),
      e('button', {
        onClick: sendMessage,
        disabled: loading || !input.trim() || imageUploading,
        className: 'send-btn'
      }, loading || imageUploading ? '...' : 'Send')
    ),
  );
}

function Message({ msg, onSeverityClick, onAgeSubmit, patientAge, setPatientAge, loading }) {
  if (msg.hospitals && Array.isArray(msg.hospitals)) {
    return e('div', { className: 'msg deva' },
      e('div', { className: 'msg-text' }, msg.text),
      e('div', { className: 'hospitals' },
        msg.hospitals.map((h, i) =>
          e('div', { key: i, className: 'hospital' },
            e('strong', { className: 'hospital-name' }, h.name || 'Unknown Hospital'),
            e('div', { className: 'hospital-address' }, h.address || 'Address not available'),
            e('div', { className: 'hospital-phone' }, '📞 ' + (h.phone || 'Phone not available')),
            h.distanceMeters > 0 && e('div', { className: 'hospital-distance' },
              '📍 ' + (h.distanceMeters < 1000 
                ? h.distanceMeters + 'm away' 
                : (h.distanceMeters / 1000).toFixed(1) + 'km away')
            )
          )
        )
      )
    );
  }
  
  return e('div', { className: 'msg ' + (msg.who === 'user' ? 'user' : 'deva') },
    msg.imageUrl && e('div', { className: 'msg-image' },
      e('img', {
        src: msg.imageUrl,
        alt: msg.imageName || 'Uploaded image',
        className: 'uploaded-image'
      })
    ),
    e('div', { className: 'msg-text' }, msg.text),
    msg.showSeverityScale && e('div', { className: 'severity-inline' },
      e('div', { className: 'severity-label' }, 'Rate severity (1-10):'),
      e('div', { className: 'scale' },
        Array.from({ length: 10 }).map((_, i) => {
          const val = i + 1;
          // Updated categories: 1-2 Minor, 3-5 Medium, 6-7 Major, 8-10 Emergency
          const severityClass = val <= 2 ? 'minor' : val <= 5 ? 'major' : val <= 7 ? 'high' : 'emergency';
          return e('button', {
            key: val,
            onClick: () => onSeverityClick && onSeverityClick(val),
            className: `severity-btn ${severityClass}`,
            disabled: loading
          }, val);
        })
      ),
      e('div', { className: 'severity-legend' },
        e('span', { className: 'legend-item minor' }, '1-2: Minor'),
        e('span', { className: 'legend-item major' }, '3-5: Medium'),
        e('span', { className: 'legend-item high' }, '6-7: Major'),
        e('span', { className: 'legend-item emergency' }, '8-10: Emergency')
      )
    ),
    msg.showAgeInput && e('div', { className: 'age-input-inline' },
      e('div', { className: 'age-controls' },
        e('input', {
          type: 'number',
          min: '1',
          max: '150',
          value: patientAge || '',
          onChange: (e) => setPatientAge && setPatientAge(e.target.value),
          placeholder: 'Enter your age',
          onKeyDown: (ev) => {
            if (ev.key === 'Enter') {
              ev.preventDefault();
              onAgeSubmit && onAgeSubmit();
            }
          },
          className: 'age-field-inline'
        }),
        e('button', {
          onClick: () => onAgeSubmit && onAgeSubmit(),
          disabled: !patientAge || loading,
          className: 'age-submit-btn-inline'
        }, 'Submit')
      )
    )
  );
}

const root = ReactDOM.createRoot(document.getElementById('root'));
root.render(e(App));
