
document.addEventListener("DOMContentLoaded", () => {

    const API_URL = "/api/students";

    const studentTableBody = document.getElementById("studentTableBody");
    const addStudentBtn = document.getElementById("addStudentBtn");

    // Load students from the database
    async function loadStudents() {

        try {
            studentTableBody.innerHTML = `
                <tr>
                    <td colspan="6">Loading students...</td>
                </tr>
            `;

            const response = await fetch(API_URL);

            if (!response.ok) {
                throw new Error("Unable to fetch student records. Server error: " + response.status);
            }

            const students = await response.json();

            displayStudents(students);

        } catch (error) {

            console.error("Error loading students:", error);

            studentTableBody.innerHTML = `
                <tr>
                    <td colspan="6">
                        Unable to load students. Please check the backend.
                    </td>
                </tr>
            `;
        }
    }

    // Display students in the HTML table
    function displayStudents(students) {

        studentTableBody.innerHTML = "";

        if (!Array.isArray(students) || students.length === 0) {

            studentTableBody.innerHTML = `
                <tr>
                    <td colspan="6">No student records found.</td>
                </tr>
            `;

            return;
        }

        students.forEach(student => {

            const row = document.createElement("tr");

            const values = [
                student.studentId,
                student.firstName,
                student.lastName,
                student.major,
                student.phone,
                student.gpa
            ];

            values.forEach(value => {

                const cell = document.createElement("td");

                cell.textContent = value ?? "-";

                row.appendChild(cell);
            });

            studentTableBody.appendChild(row);
        });
    }

    // Add Student button
    if (addStudentBtn) {

        addStudentBtn.addEventListener("click", () => {
            window.location.href = "#add-student";
        });

    }

    // Load records when the page opens
    loadStudents();

});
