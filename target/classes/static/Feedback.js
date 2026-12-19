
const API_URL = "/feedback";

let feedbackList = [];
let editingId = null;

const feedbackForm = document.getElementById("feedbackForm");
const feedbackTable = document.getElementById("feedbackTable");
const message = document.getElementById("message");

const tokenIdInput = document.getElementById("tokenId");
const ratingInput = document.getElementById("rating");
const waitInput = document.getElementById("waitSatisfaction");
const commentInput = document.getElementById("comment");

const submitBtn = document.getElementById("submitBtn");
const cancelBtn = document.getElementById("cancelBtn");

// Load feedback when page opens
document.addEventListener("DOMContentLoaded", fetchFeedback);

// Fetch all feedback
async function fetchFeedback() {
    try {
        const response = await fetch(`${API_URL}/fetch`);

        if (!response.ok) {
            throw new Error("Unable to fetch feedback");
        }

        feedbackList = await response.json();

        displayFeedback(feedbackList);
        updateSummary();

    } catch (error) {
        showMessage(error.message, "red");
    }
}

// Display feedback records
function displayFeedback(list) {
    feedbackTable.innerHTML = "";

    if (list.length === 0) {
        feedbackTable.innerHTML =
            `<tr><td colspan="8">No feedback records found</td></tr>`;
        return;
    }

    list.forEach(feedback => {
        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${escapeHTML(feedback.id)}</td>
            <td>${escapeHTML(feedback.tokenId)}</td>
            <td>${escapeHTML(feedback.customerId ?? "-")}</td>
            <td>${escapeHTML(feedback.rating)} / 5</td>
            <td>${escapeHTML(feedback.waitSatisfaction)} / 5</td>
            <td>${escapeHTML(feedback.comment || "-")}</td>
            <td>${escapeHTML(formatDate(feedback.createdAt))}</td>
            <td>
                <button class="edit-btn"
                    onclick="editFeedback(${Number(feedback.id)})">
                    Edit
                </button>

                <button class="delete-btn"
                    onclick="deleteFeedback(${Number(feedback.id)})">
                    Delete
                </button>
            </td>
        `;

        feedbackTable.appendChild(row);
    });
}

// Add or update feedback
feedbackForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const feedback = {
        tokenId: Number(tokenIdInput.value),
        rating: Number(ratingInput.value),
        waitSatisfaction: Number(waitInput.value),
        comment: commentInput.value.trim()
    };

    if (!Number.isSafeInteger(feedback.tokenId) || feedback.tokenId <= 0) {
        showMessage("Enter a valid Token ID", "red");
        return;
    }

    if (feedback.rating < 1 || feedback.rating > 5 ||
        feedback.waitSatisfaction < 1 || feedback.waitSatisfaction > 5) {
        showMessage("Ratings must be between 1 and 5", "red");
        return;
    }

    const isEditing = editingId !== null;

    const url = isEditing
        ? `${API_URL}/update/${editingId}`
        : `${API_URL}/insert`;

    const method = isEditing ? "PUT" : "POST";

    try {
        submitBtn.disabled = true;

        const response = await fetch(url, {
            method: method,
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(feedback)
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || "Unable to save feedback");
        }

        showMessage(
            isEditing
                ? "Feedback updated successfully!"
                : "Feedback submitted successfully!",
            "green"
        );

        resetForm();
        await fetchFeedback();

    } catch (error) {
        showMessage(error.message, "red");
    } finally {
        submitBtn.disabled = false;
    }
});

// Edit feedback
function editFeedback(id) {
    const feedback = feedbackList.find(item => Number(item.id) === id);

    if (!feedback) {
        showMessage("Feedback record not found", "red");
        return;
    }

    editingId = id;

    tokenIdInput.value = feedback.tokenId;
    tokenIdInput.readOnly = true;

    ratingInput.value = feedback.rating;
    waitInput.value = feedback.waitSatisfaction;
    commentInput.value = feedback.comment || "";

    document.getElementById("formTitle").textContent = "Update Feedback";
    submitBtn.textContent = "Update Feedback";
    cancelBtn.hidden = false;

    window.scrollTo({ top: 0, behavior: "smooth" });
}

// Cancel editing
function cancelEdit() {
    resetForm();
    showMessage("", "");
}

// Reset form
function resetForm() {
    feedbackForm.reset();

    editingId = null;
    tokenIdInput.readOnly = false;

    document.getElementById("formTitle").textContent = "Submit Feedback";
    submitBtn.textContent = "Submit Feedback";
    cancelBtn.hidden = true;
}

// Delete feedback
async function deleteFeedback(id) {
    if (!confirm("Are you sure you want to delete this feedback?")) {
        return;
    }

    try {
        const response = await fetch(`${API_URL}/delete/${id}`, {
            method: "DELETE"
        });

        if (!response.ok) {
            throw new Error("Unable to delete feedback");
        }

        if (editingId === id) {
            resetForm();
        }

        showMessage("Feedback deleted successfully!", "green");
        await fetchFeedback();

    } catch (error) {
        showMessage(error.message, "red");
    }
}

// Search feedback
document.getElementById("searchInput")
    .addEventListener("input", function() {

        const searchValue = this.value.toLowerCase();

        const filteredList = feedbackList.filter(feedback =>
            String(feedback.id).includes(searchValue) ||
            String(feedback.tokenId).includes(searchValue) ||
            String(feedback.customerId ?? "").includes(searchValue) ||
            String(feedback.rating).includes(searchValue) ||
            String(feedback.waitSatisfaction).includes(searchValue) ||
            (feedback.comment || "").toLowerCase().includes(searchValue)
        );

        displayFeedback(filteredList);
    });

// Update summary cards
function updateSummary() {
    const total = feedbackList.length;

    const avgRating = total
        ? feedbackList.reduce((sum, item) => sum + Number(item.rating || 0), 0) / total
        : 0;

    const avgWait = total
        ? feedbackList.reduce((sum, item) => sum + Number(item.waitSatisfaction || 0), 0) / total
        : 0;

    document.getElementById("totalFeedback").textContent = total;
    document.getElementById("averageRating").textContent =
        `${avgRating.toFixed(1)} / 5`;
    document.getElementById("averageWait").textContent =
        `${avgWait.toFixed(1)} / 5`;
}

// Display messages
function showMessage(text, color) {
    message.textContent = text;
    message.style.color = color;
}

// Format date
function formatDate(dateValue) {
    if (!dateValue) return "-";

    const date = new Date(dateValue);

    return isNaN(date.getTime())
        ? dateValue
        : date.toLocaleString();
}

// Escape HTML values before displaying API data
function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[character]);
}
