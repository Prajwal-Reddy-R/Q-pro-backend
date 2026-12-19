
const API_URL = "/notification";

let notifications = [];
let editingId = null;

const form = document.getElementById("notificationForm");
const table = document.getElementById("notificationTable");
const formMessage = document.getElementById("formMessage");

// Safely display text in the table
function escapeHTML(value) {
    return String(value ?? "-").replace(/[&<>"']/g, function (character) {
        return {
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        }[character];
    });
}

// Fetch all notifications
async function fetchNotifications() {
    try {
        const response = await fetch(`${API_URL}/fetch`);

        if (!response.ok) {
            throw new Error("Unable to fetch notifications");
        }

        notifications = await response.json();

        displayNotifications(notifications);
        updateSummary();

    } catch (error) {
        console.error(error);
        table.innerHTML =
            `<tr><td colspan="11">Unable to load notifications. Check your backend.</td></tr>`;
    }
}

// Display notification records
function displayNotifications(data) {
    if (!data || data.length === 0) {
        table.innerHTML =
            `<tr><td colspan="11">No notifications found.</td></tr>`;
        return;
    }

    table.innerHTML = data.map(notification => {
        const delivered = notification.isDelivered === true;
        const acknowledged = notification.isAcknowledged === true;

        return `
            <tr>
                <td>${escapeHTML(notification.id)}</td>
                <td>${escapeHTML(notification.customerId)}</td>
                <td>${escapeHTML(notification.tokenId)}</td>
                <td>${escapeHTML(notification.type)}</td>
                <td>${escapeHTML(notification.title)}</td>
                <td>${escapeHTML(notification.message)}</td>
                <td>${escapeHTML(notification.deliveryChannel)}</td>

                <td>
                    <span class="status ${delivered ? "delivered" : "pending"}">
                        ${delivered ? "Delivered" : "Pending"}
                    </span>
                </td>

                <td>
                    <span class="status ${acknowledged ? "acknowledged" : "not-acknowledged"}">
                        ${acknowledged ? "Yes" : "No"}
                    </span>
                </td>

                <td>${escapeHTML(notification.createdAt
                    ? new Date(notification.createdAt).toLocaleString()
                    : "-")}</td>

                <td>
                    <button class="edit-btn"
                        onclick="editNotification(${Number(notification.id)})">
                        Edit
                    </button>

                    <button class="delete-btn"
                        onclick="deleteNotification(${Number(notification.id)})">
                        Delete
                    </button>
                </td>
            </tr>
        `;
    }).join("");
}

// Update summary cards
function updateSummary() {
    document.getElementById("totalCount").innerText =
        notifications.length;

    document.getElementById("deliveredCount").innerText =
        notifications.filter(n => n.isDelivered === true).length;

    document.getElementById("pendingCount").innerText =
        notifications.filter(n => n.isDelivered !== true).length;

    document.getElementById("acknowledgedCount").innerText =
        notifications.filter(n => n.isAcknowledged === true).length;
}

// Insert or update notification
form.addEventListener("submit", async function (event) {
    event.preventDefault();

    const notification = {
        tenantId: Number(document.getElementById("tenantId").value),
        branchId: Number(document.getElementById("branchId").value),
        tokenId: Number(document.getElementById("tokenId").value),
        customerId: Number(document.getElementById("customerId").value),
        type: document.getElementById("type").value.trim(),
        title: document.getElementById("title").value.trim(),
        message: document.getElementById("message").value.trim(),
        deliveryChannel: document.getElementById("deliveryChannel").value,
        isDelivered: document.getElementById("isDelivered").checked,
        isAcknowledged: document.getElementById("isAcknowledged").checked
    };

    // Preserve acknowledgement time when editing an existing record
    if (editingId !== null) {
        const existing = notifications.find(n => n.id === editingId);

        notification.acknowledgedAt = existing?.acknowledgedAt ?? null;
    } else {
        notification.acknowledgedAt = null;
    }

    const url = editingId !== null
        ? `${API_URL}/update/${editingId}`
        : `${API_URL}/insert`;

    const method = editingId !== null ? "PUT" : "POST";

    try {
        const response = await fetch(url, {
            method: method,
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(notification)
        });

        if (!response.ok) {
            throw new Error(await response.text() ||
                "Unable to save notification");
        }

        formMessage.innerText = editingId !== null
            ? "Notification updated successfully!"
            : "Notification added successfully!";

        formMessage.style.color = "green";

        resetForm();
        await fetchNotifications();

    } catch (error) {
        console.error(error);
        formMessage.innerText = "Error: " + error.message;
        formMessage.style.color = "red";
    }
});

// Edit notification
function editNotification(id) {
    const notification = notifications.find(n => n.id === id);

    if (!notification) {
        alert("Notification not found");
        return;
    }

    editingId = id;

    document.getElementById("tenantId").value = notification.tenantId;
    document.getElementById("branchId").value = notification.branchId;
    document.getElementById("tokenId").value = notification.tokenId;
    document.getElementById("customerId").value = notification.customerId;
    document.getElementById("type").value = notification.type;
    document.getElementById("title").value = notification.title;
    document.getElementById("message").value = notification.message;
    document.getElementById("deliveryChannel").value =
        notification.deliveryChannel || "WEB_PUSH";

    document.getElementById("isDelivered").checked =
        notification.isDelivered === true;

    document.getElementById("isAcknowledged").checked =
        notification.isAcknowledged === true;

    document.getElementById("formHeading").innerText =
        "Update Notification";

    document.getElementById("submitBtn").innerText =
        "Update Notification";

    document.getElementById("cancelBtn").hidden = false;

    formMessage.innerText = "";

    window.scrollTo({
        top: 0,
        behavior: "smooth"
    });
}

// Delete notification
async function deleteNotification(id) {
    const confirmDelete = confirm(
        "Are you sure you want to delete this notification?"
    );

    if (!confirmDelete) {
        return;
    }

    try {
        const response = await fetch(`${API_URL}/delete/${id}`, {
            method: "DELETE"
        });

        if (!response.ok) {
            throw new Error("Unable to delete notification");
        }

        alert("Notification deleted successfully!");

        if (editingId === id) {
            resetForm();
        }

        await fetchNotifications();

    } catch (error) {
        console.error(error);
        alert("Error deleting notification: " + error.message);
    }
}

// Reset form
function resetForm() {
    form.reset();

    editingId = null;

    document.getElementById("formHeading").innerText =
        "Create Notification";

    document.getElementById("submitBtn").innerText =
        "Add Notification";

    document.getElementById("cancelBtn").hidden = true;
}

// Search notifications
document.getElementById("searchInput").addEventListener("input", function () {
    const searchValue = this.value.toLowerCase();

    const filtered = notifications.filter(notification => {
        return (
            String(notification.id).includes(searchValue) ||
            String(notification.customerId).includes(searchValue) ||
            String(notification.title || "").toLowerCase().includes(searchValue) ||
            String(notification.message || "").toLowerCase().includes(searchValue) ||
            String(notification.type || "").toLowerCase().includes(searchValue)
        );
    });

    displayNotifications(filtered);
});

// Load notifications when page opens
fetchNotifications();
