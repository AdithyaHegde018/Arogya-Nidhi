const express = require('express');
const cors = require('cors');
const sqlite3 = require('sqlite3').verbose();

const app = express();
app.use(cors());
app.use(express.json());

// Initialize SQLite Database
const db = new sqlite3.Database(':memory:');

db.serialize(() => {
  db.run(`CREATE TABLE hospitals (
    id TEXT PRIMARY KEY,
    name TEXT,
    latitude REAL,
    longitude REAL,
    acceptedSchemes TEXT
  )`);

  // Insert mock data
  const stmt = db.prepare("INSERT INTO hospitals VALUES (?, ?, ?, ?, ?)");
  stmt.run("1", "City Hospital", 28.6139, 77.2090, JSON.stringify(["Ayushman Bharat Yojana", "State BPL Health Scheme"]));
  stmt.run("2", "District Care", 28.6200, 77.2100, JSON.stringify(["Chief Minister's Health Relief Fund"]));
  stmt.finalize();
});

// Auth Route
app.post('/api/auth/login', (req, res) => {
  const { email, password } = req.body;
  if (email && password) {
    res.json({ token: "mock-jwt-token-123", userId: "user-1", userName: "John Doe" });
  } else {
    res.status(400).json({ error: "Invalid credentials" });
  }
});

// Hospitals Route
app.get('/api/hospitals', (req, res) => {
  db.all("SELECT * FROM hospitals", (err, rows) => {
    if (err) {
      res.status(500).json({ error: err.message });
      return;
    }
    const hospitals = rows.map(row => ({
      ...row,
      acceptedSchemes: JSON.parse(row.acceptedSchemes)
    }));
    res.json(hospitals);
  });
});

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
  console.log(`Arogya-Nidhi Backend running on port ${PORT}`);
});
