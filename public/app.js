const API_URL = '/api/students';

// DOM Elements
const form = document.getElementById('student-form');
const tbody = document.getElementById('students-tbody');
const messageBox = document.getElementById('message-box');
const searchInput = document.getElementById('search-input');
const editModeInput = document.getElementById('edit-mode');
const formTitle = document.getElementById('form-title');
const cancelBtn = document.getElementById('cancel-btn');
const submitBtn = document.getElementById('submit-btn');
const noDataMsg = document.getElementById('no-data-msg');
const table = document.getElementById('students-table');

let allStudents = [];

// Initialize app
document.addEventListener('DOMContentLoaded', fetchStudents);

// Handle form submission
form.addEventListener('submit', async (e) => {
    e.preventDefault();

    const studentData = {
        name: document.getElementById('name').value.trim(),
        rollNumber: document.getElementById('rollNumber').value.trim(),
        grade: document.getElementById('grade').value.trim(),
        email: document.getElementById('email').value.trim()
    };

    const editRollNumber = editModeInput.value;

    try {
        if (editRollNumber) {
            // Edit existing student
            const res = await fetch(`${API_URL}/${editRollNumber}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(studentData)
            });
            const data = await res.json();
            if (!res.ok) throw new Error(data.error);
            showMessage('Student updated successfully!', 'success');
            resetForm();
        } else {
            // Add new student
            const res = await fetch(API_URL, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(studentData)
            });
            const data = await res.json();
            if (!res.ok) throw new Error(data.error);
            showMessage('Student added successfully!', 'success');
            form.reset();
        }
        fetchStudents();
    } catch (err) {
        showMessage(err.message, 'error');
    }
});

// Search functionality
searchInput.addEventListener('input', (e) => {
    const term = e.target.value.toLowerCase();
    const filtered = allStudents.filter(s => s.rollNumber.toLowerCase().includes(term));
    renderTable(filtered);
});

// Cancel edit
cancelBtn.addEventListener('click', resetForm);

// Fetch all students
async function fetchStudents() {
    try {
        const res = await fetch(API_URL);
        allStudents = await res.json();
        renderTable(allStudents);
    } catch (err) {
        showMessage('Failed to load students. Is the server running?', 'error');
    }
}

// Render table
function renderTable(students) {
    tbody.innerHTML = '';
    
    if (students.length === 0) {
        table.classList.add('hidden');
        noDataMsg.classList.remove('hidden');
        return;
    }

    table.classList.remove('hidden');
    noDataMsg.classList.add('hidden');

    students.forEach(student => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${student.name}</td>
            <td><strong>${student.rollNumber}</strong></td>
            <td>${student.grade}</td>
            <td>${student.email}</td>
            <td>
                <button class="btn btn-small btn-edit" onclick="editStudent('${student.rollNumber}')">Edit</button>
                <button class="btn btn-small btn-delete" onclick="deleteStudent('${student.rollNumber}')">Delete</button>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

// Edit student setup
window.editStudent = (rollNumber) => {
    const student = allStudents.find(s => s.rollNumber === rollNumber);
    if (!student) return;

    document.getElementById('name').value = student.name;
    document.getElementById('rollNumber').value = student.rollNumber;
    document.getElementById('rollNumber').disabled = true; // Cannot change roll number once assigned
    document.getElementById('grade').value = student.grade;
    document.getElementById('email').value = student.email;

    editModeInput.value = student.rollNumber;
    formTitle.textContent = 'Edit Student';
    submitBtn.textContent = 'Update Student';
    cancelBtn.classList.remove('hidden');
};

// Delete student
window.deleteStudent = async (rollNumber) => {
    if (!confirm(`Are you sure you want to delete student with Roll Number: ${rollNumber}?`)) return;

    try {
        const res = await fetch(`${API_URL}/${rollNumber}`, { method: 'DELETE' });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error);
        
        showMessage('Student deleted successfully!', 'success');
        if (editModeInput.value === rollNumber) resetForm();
        fetchStudents();
    } catch (err) {
        showMessage(err.message, 'error');
    }
};

// Reset form to Add mode
function resetForm() {
    form.reset();
    document.getElementById('rollNumber').disabled = false;
    editModeInput.value = '';
    formTitle.textContent = 'Add New Student';
    submitBtn.textContent = 'Save Student';
    cancelBtn.classList.add('hidden');
    messageBox.classList.add('hidden');
}

// Show temporary message
function showMessage(text, type) {
    messageBox.textContent = text;
    messageBox.className = `message ${type}`;
    messageBox.classList.remove('hidden');
    
    // Auto-hide after 3 seconds
    setTimeout(() => {
        messageBox.classList.add('hidden');
    }, 3000);
}