const express = require('express');
const cors = require('cors');
const fs = require('fs');
const path = require('path');

const app = express();
const PORT = 3000;
const dataFile = path.join(__dirname, 'data', 'students.json');

// Middleware
app.use(cors());
app.use(express.json());
app.use(express.static(path.join(__dirname, 'public'))); // Serve HTML/CSS/JS

// Ensure data file exists
if (!fs.existsSync(dataFile)) {
    fs.writeFileSync(dataFile, JSON.stringify([]));
}

// Helper to read data
const readData = () => {
    try {
        const data = fs.readFileSync(dataFile, 'utf8');
        return JSON.parse(data);
    } catch (err) {
        console.error('Error reading data:', err);
        return [];
    }
};

// Helper to write data
const writeData = (data) => {
    try {
        fs.writeFileSync(dataFile, JSON.stringify(data, null, 2));
    } catch (err) {
        console.error('Error writing data:', err);
    }
};

// --- API Endpoints ---

// GET all students
app.get('/api/students', (req, res) => {
    const students = readData();
    res.json(students);
});

// GET a specific student by roll number
app.get('/api/students/:rollNumber', (req, res) => {
    const students = readData();
    const student = students.find(s => s.rollNumber.toLowerCase() === req.params.rollNumber.toLowerCase());
    if (student) {
        res.json(student);
    } else {
        res.status(404).json({ error: 'Student not found' });
    }
});

// POST a new student
app.post('/api/students', (req, res) => {
    const { name, rollNumber, grade, email } = req.body;
    
    // Basic validation
    if (!name || !rollNumber || !grade || !email) {
        return res.status(400).json({ error: 'All fields are required.' });
    }

    const students = readData();
    
    // Check for duplicate roll number
    if (students.some(s => s.rollNumber.toLowerCase() === rollNumber.toLowerCase())) {
        return res.status(400).json({ error: 'A student with this roll number already exists.' });
    }

    const newStudent = { name, rollNumber, grade, email };
    students.push(newStudent);
    writeData(students);
    
    res.status(201).json(newStudent);
});

// PUT (Edit) an existing student
app.put('/api/students/:rollNumber', (req, res) => {
    const { name, grade, email } = req.body;
    const students = readData();
    const index = students.findIndex(s => s.rollNumber.toLowerCase() === req.params.rollNumber.toLowerCase());

    if (index === -1) {
        return res.status(404).json({ error: 'Student not found' });
    }

    // Update fields if provided
    if (name) students[index].name = name;
    if (grade) students[index].grade = grade;
    if (email) students[index].email = email;

    writeData(students);
    res.json(students[index]);
});

// DELETE a student
app.delete('/api/students/:rollNumber', (req, res) => {
    let students = readData();
    const initialLength = students.length;
    
    students = students.filter(s => s.rollNumber.toLowerCase() !== req.params.rollNumber.toLowerCase());

    if (students.length === initialLength) {
        return res.status(404).json({ error: 'Student not found' });
    }

    writeData(students);
    res.json({ message: 'Student deleted successfully' });
});

// Start the server
app.listen(PORT, () => {
    console.log(`Server is running on http://localhost:${PORT}`);
});