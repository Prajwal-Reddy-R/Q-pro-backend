
// Display current date
const currentDate = document.getElementById("currentDate");

const today = new Date();

currentDate.innerText = today.toLocaleDateString("en-IN", {
    day: "numeric",
    month: "long",
    year: "numeric"
});


// Temporary testing scope
const tenantId = 1;
const branchId = 1;


// Load Dashboard Data
async function loadDashboard() {

    try {

        // Fetch customers
        const customerResponse = await fetch("/customer/fetch");

        if (!customerResponse.ok) {
            throw new Error("Unable to fetch customers");
        }

        const customers = await customerResponse.json();


        // Fetch tokens
        const tokenResponse = await fetch("/token/fetch");

        if (!tokenResponse.ok) {
            throw new Error("Unable to fetch tokens");
        }

        const tokens = await tokenResponse.json();


        // Filter current tenant and branch
        const branchTokens = tokens.filter(token =>
            Number(token.tenantId) === tenantId &&
            Number(token.branchId) === branchId
        );


        // Calculate Dashboard Values
        const totalCustomers = customers.filter(customer =>
            Number(customer.tenantId) === tenantId
        ).length;

        const activeTokens = branchTokens.filter(token =>
            ["WAITING", "CALLED", "SERVING"].includes(token.status)
        ).length;

        const waitingCustomers = branchTokens.filter(token =>
            token.status === "WAITING"
        ).length;

        const completedServices = branchTokens.filter(token =>
            token.status === "COMPLETED"
        ).length;

        const currentlyServing = branchTokens.filter(token =>
            token.status === "SERVING"
        ).length;


        // Display Summary Cards
        document.getElementById("totalCustomers").innerText =
            totalCustomers;

        document.getElementById("activeTokens").innerText =
            activeTokens;

        document.getElementById("waitingCustomers").innerText =
            waitingCustomers;

        document.getElementById("completedServices").innerText =
            completedServices;

        document.getElementById("currentlyServing").innerText =
            currentlyServing;


        // Fetch Analytics Dashboard Data
        const analyticsResponse = await fetch(
            `/api/admin/analytics/dashboard?tenantId=${tenantId}&branchId=${branchId}`
        );

        if (!analyticsResponse.ok) {
            throw new Error("Unable to fetch analytics data");
        }

        const analytics = await analyticsResponse.json();


        // Display Average Waiting Time
        const waitingTimeElement =
            document.getElementById("averageWaitingTime");

        if (waitingTimeElement) {

            const averageWait =
                Number(analytics.averageWaitMinutes ?? 0);

            waitingTimeElement.innerText =
                `${averageWait.toFixed(2)} min`;
        }


        // Load Weekly Activity Chart
        loadWeeklyActivity(branchTokens);


        // Load Recent Customer Activity
        loadRecentActivity(branchTokens, customers);


    } catch (error) {

        console.error("Dashboard Error:", error);

        alert("Unable to load dashboard data. Check the backend.");

    }
}


// Weekly Activity Chart
function loadWeeklyActivity(tokens) {

    const chartColumns =
        document.querySelectorAll(".chart-column");

    // Get today's date without time
    const today = new Date();

    today.setHours(0, 0, 0, 0);


    // Prepare the last 7 days
    const weeklyData = [];

    for (let i = 6; i >= 0; i--) {

        const date = new Date(today);

        date.setDate(today.getDate() - i);

        weeklyData.push({
            date: date,
            count: 0
        });
    }


    // Count tokens issued on each day
    tokens.forEach(token => {

        if (!token.issuedAt) {
            return;
        }

        const issuedDate = new Date(token.issuedAt);

        if (isNaN(issuedDate.getTime())) {
            return;
        }

        issuedDate.setHours(0, 0, 0, 0);

        weeklyData.forEach(day => {

            if (issuedDate.getTime() === day.date.getTime()) {
                day.count++;
            }

        });

    });


    // Find maximum count for chart scaling
    const maximumCount = Math.max(
        ...weeklyData.map(day => day.count),
        1
    );


    // Update chart bars and labels
    chartColumns.forEach((column, index) => {

        if (!weeklyData[index]) {
            return;
        }

        const day = weeklyData[index];

        const bar = column.querySelector(".bar");
        const label = column.querySelector("span");

        // Display weekday
        if (label) {
            label.innerText = day.date.toLocaleDateString("en-IN", {
                weekday: "short"
            });
        }

        // Calculate bar height
        const barHeight = day.count === 0
            ? 0
            : Math.max((day.count / maximumCount) * 100, 5);

        if (bar) {

            bar.style.height = `${barHeight}%`;

            // Show actual count on hover
            bar.title = `${day.count} tokens`;
        }

    });

}


// Recent Customer Activity
function loadRecentActivity(tokens, customers) {

    const activityTable = document.getElementById("activityTable");

    if (!activityTable) {
        return;
    }


    // Create customer lookup using customer ID
    const customerMap = new Map();

    customers.forEach(customer => {

        customerMap.set(
            Number(customer.id),
            customer.fullName ||
            customer.customerName ||
            customer.name ||
            "Unknown Customer"
        );

    });


    // Sort tokens by latest issued date
    const recentTokens = [...tokens]
        .sort((a, b) =>
            new Date(b.issuedAt || 0) - new Date(a.issuedAt || 0)
        )
        .slice(0, 5);


    // Check if tokens are available
    if (recentTokens.length === 0) {

        activityTable.innerHTML = `
            <tr>
                <td colspan="4">No recent activity found</td>
            </tr>
        `;

        return;
    }


    // Display actual token records
    activityTable.innerHTML = recentTokens.map(token => {

        const customerName =
            customerMap.get(Number(token.customerId)) ||
            "Unknown Customer";

        const serviceName =
            token.serviceId
                ? `Service ${token.serviceId}`
                : "N/A";

        const status = token.status || "UNKNOWN";

        const statusClass =
            status.toLowerCase().replace(/[^a-z0-9_-]/g, "");


        return `
            <tr>

                <td>
                    ${escapeHTML(token.tokenNumber || token.id)}
                </td>

                <td>
                    ${escapeHTML(customerName)}
                </td>

                <td>
                    ${escapeHTML(serviceName)}
                </td>

                <td>
                    <span class="table-status ${statusClass}">
                        ${escapeHTML(status)}
                    </span>
                </td>

            </tr>
        `;

    }).join("");

}


// Escape HTML values
function escapeHTML(value) {

    return String(value).replace(/[&<>"']/g, character => ({

        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"

    })[character]);

}


// Load dashboard when page opens
loadDashboard();
