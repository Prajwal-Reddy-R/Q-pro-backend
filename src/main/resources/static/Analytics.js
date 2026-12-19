
const API_URL = "/api/admin/analytics";

const tenantInput = document.getElementById("tenantId");
const branchInput = document.getElementById("branchId");

const dashboardMessage = document.getElementById("dashboardMessage");
const replayMessage = document.getElementById("replayMessage");
const insightsMessage = document.getElementById("insightsMessage");
const rollupMessage = document.getElementById("rollupMessage");

// Get tenant and branch IDs
function getFilterIds() {
    const tenantId = Number(tenantInput.value);
    const branchId = Number(branchInput.value);

    if (!Number.isSafeInteger(tenantId) || tenantId <= 0 ||
        !Number.isSafeInteger(branchId) || branchId <= 0) {
        throw new Error("Enter valid Tenant ID and Branch ID.");
    }

    return { tenantId, branchId };
}

// Escape API values before displaying them
function escapeHTML(value) {
    return String(value ?? "-").replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[character]);
}

// Display messages
function showMessage(element, text, type) {
    element.textContent = text;
    element.className = "message " + (type || "");
}

// Fetch JSON response
async function fetchJSON(url, options = {}) {
    const response = await fetch(url, options);

    if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || `Request failed: ${response.status}`);
    }

    return response.json();
}

// Format numbers
function formatNumber(value, suffix = "") {
    if (value === null || value === undefined) {
        return "--";
    }

    return `${value}${suffix}`;
}

// 1. Load Analytics Dashboard
document.getElementById("loadDashboardBtn")
    .addEventListener("click", loadDashboard);

async function loadDashboard() {
    try {
        const { tenantId, branchId } = getFilterIds();

        showMessage(dashboardMessage, "Loading analytics...", "");

        const data = await fetchJSON(
            `${API_URL}/dashboard?tenantId=${tenantId}&branchId=${branchId}`
        );

        document.getElementById("queueHealthScore").textContent =
            formatNumber(data.queueHealthScore);

        document.getElementById("fairnessScore").textContent =
            formatNumber(data.jainsFairnessScore);

        document.getElementById("abandonmentRate").textContent =
            formatNumber(data.abandonmentRate, "%");

        document.getElementById("noShowRate").textContent =
            formatNumber(data.noShowRate, "%");

        document.getElementById("averageWait").textContent =
            formatNumber(data.averageWaitMinutes, " min");

        document.getElementById("averageService").textContent =
            formatNumber(data.averageServiceMinutes, " min");

        document.getElementById("counterUtilization").textContent =
            formatNumber(data.counterUtilizationPct, "%");

        displayHeatmap(data.heatmap || []);
        displayPeakHours(data.peakHours || []);

        showMessage(
            dashboardMessage,
            "Analytics loaded successfully!",
            "success"
        );

    } catch (error) {
        showMessage(dashboardMessage, error.message, "error");
    }
}

// Display Heatmap
function displayHeatmap(heatmap) {
    const table = document.getElementById("heatmapTable");

    table.innerHTML = "";

    if (heatmap.length === 0) {
        table.innerHTML = `
            <tr>
                <td colspan="3" class="empty-row">
                    No heatmap data available
                </td>
            </tr>`;
        return;
    }

    heatmap.forEach(item => {
        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${escapeHTML(item.dayOfWeek)}</td>
            <td>${escapeHTML(item.hour)}</td>
            <td>${escapeHTML(item.tokenCount)}</td>
        `;

        table.appendChild(row);
    });
}

// Display Peak Hours
function displayPeakHours(peakHours) {
    const table = document.getElementById("peakHoursTable");

    table.innerHTML = "";

    if (peakHours.length === 0) {
        table.innerHTML = `
            <tr>
                <td colspan="2" class="empty-row">
                    No peak hour data available
                </td>
            </tr>`;
        return;
    }

    peakHours.forEach(item => {
        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${escapeHTML(item.hour)}</td>
            <td>${escapeHTML(item.tokenCount)}</td>
        `;

        table.appendChild(row);
    });
}

// 2. Queue Replay
document.getElementById("replayBtn")
    .addEventListener("click", loadQueueReplay);

async function loadQueueReplay() {
    try {
        const { tenantId, branchId } = getFilterIds();

        const startTime = document.getElementById("startTime").value;
        const endTime = document.getElementById("endTime").value;

        if (!startTime || !endTime) {
            throw new Error("Select both start time and end time.");
        }

        if (new Date(startTime) >= new Date(endTime)) {
            throw new Error("End time must be later than start time.");
        }

        showMessage(replayMessage, "Loading queue replay...", "");

        const params = new URLSearchParams({
            tenantId,
            branchId,
            startTime: startTime + ":00",
            endTime: endTime + ":00"
        });

        const events = await fetchJSON(
            `${API_URL}/replay?${params.toString()}`
        );

        displayReplay(events);

        showMessage(
            replayMessage,
            `${events.length} queue events loaded successfully.`,
            "success"
        );

    } catch (error) {
        showMessage(replayMessage, error.message, "error");
    }
}

// Display Queue Replay
function displayReplay(events) {
    const table = document.getElementById("replayTable");

    table.innerHTML = "";

    if (events.length === 0) {
        table.innerHTML = `
            <tr>
                <td colspan="8" class="empty-row">
                    No queue events found for this period
                </td>
            </tr>`;
        return;
    }

    events.forEach(event => {
        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${escapeHTML(event.id)}</td>
            <td>${escapeHTML(event.tokenId)}</td>
            <td>${escapeHTML(event.counterId)}</td>
            <td>${escapeHTML(event.eventType)}</td>
            <td>${escapeHTML(event.fromStatus)}</td>
            <td>${escapeHTML(event.toStatus)}</td>
            <td>${escapeHTML(event.actorUserId)}</td>
            <td>${escapeHTML(formatDate(event.createdAt))}</td>
        `;

        table.appendChild(row);
    });
}

// 3. Replay Count Diagnostic
document.getElementById("replayCountBtn")
    .addEventListener("click", testReplayCount);

async function testReplayCount() {
    try {
        const { tenantId, branchId } = getFilterIds();

        showMessage(replayMessage, "Checking replay count...", "");

        const count = await fetchJSON(
            `${API_URL}/replay-count-test?tenantId=${tenantId}&branchId=${branchId}`
        );

        showMessage(
            replayMessage,
            `Replay count diagnostic result: ${count}`,
            "success"
        );

    } catch (error) {
        showMessage(replayMessage, error.message, "error");
    }
}

// 4. AI Queue Insights
document.getElementById("loadInsightsBtn")
    .addEventListener("click", loadAIInsights);

async function loadAIInsights() {
    try {
        const { tenantId, branchId } = getFilterIds();

        showMessage(insightsMessage, "Loading AI insights...", "");

        const insights = await fetchJSON(
            `${API_URL}/ai-insights?tenantId=${tenantId}&branchId=${branchId}`
        );

        displayInsights(insights);

        showMessage(
            insightsMessage,
            "AI insights loaded successfully!",
            "success"
        );

    } catch (error) {
        showMessage(insightsMessage, error.message, "error");
    }
}

// Display AI Insights
function displayInsights(insights) {
    const container = document.getElementById("insightsContainer");

    container.innerHTML = "";

    if (insights.length === 0) {
        container.innerHTML = "<p>No AI insights available.</p>";
        return;
    }

    insights.forEach(item => {
        const card = document.createElement("div");

        card.className = "insight-card";

        card.innerHTML = `
            <h3>${escapeHTML(item.title)}</h3>

            <p>${escapeHTML(item.description)}</p>

            <p>
                <strong>Recommendation:</strong><br>
                ${escapeHTML(item.recommendation)}
            </p>
        `;

        container.appendChild(card);
    });
}

// 5. Trigger Manual Analytics Rollup
document.getElementById("rollupBtn")
    .addEventListener("click", triggerRollup);

async function triggerRollup() {
    const button = document.getElementById("rollupBtn");

    if (!confirm("Are you sure you want to trigger analytics rollup?")) {
        return;
    }

    try {
        button.disabled = true;

        showMessage(rollupMessage, "Triggering analytics rollup...", "");

        const response = await fetch(`${API_URL}/trigger-rollup`, {
            method: "POST"
        });

        const result = await response.text();

        if (!response.ok) {
            throw new Error(result || "Rollup failed");
        }

        showMessage(rollupMessage, result, "success");

    } catch (error) {
        showMessage(rollupMessage, error.message, "error");

    } finally {
        button.disabled = false;
    }
}

// Format date and time
function formatDate(value) {
    if (!value) return "-";

    const date = new Date(value);

    return isNaN(date.getTime())
        ? value
        : date.toLocaleString();
}
