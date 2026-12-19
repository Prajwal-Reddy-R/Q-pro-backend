
const API_URL = "/customer";

const customerForm = document.getElementById("customerForm");
const customerFormCard = document.getElementById("customerFormCard");
const customerTableBody = document.getElementById("customerTableBody");

const formMessage = document.getElementById("formMessage");
const tableMessage = document.getElementById("tableMessage");

let customers = [];


// Load customers when page opens

document.addEventListener("DOMContentLoaded", function () {

    customerFormCard.style.display = "none";

    loadCustomers();

});


// Load all customers from backend

async function loadCustomers() {

    try {

        const response = await fetch(`${API_URL}/fetch`);

        if (!response.ok) {
            throw new Error("Unable to fetch customers");
        }

        customers = await response.json();

        displayCustomers(customers);

        updateCustomerCount();

        tableMessage.innerText = "";

    }
    catch (error) {

        customerTableBody.innerHTML = "";

        tableMessage.innerText =
            "Unable to connect to customer API. Check your backend.";

        tableMessage.style.color = "red";

        console.error(error);

    }

}


// Display customers in table

function displayCustomers(customerList) {

    customerTableBody.innerHTML = "";

    if (customerList.length === 0) {

        const row = document.createElement("tr");
        const cell = document.createElement("td");

        cell.colSpan = 5;
        cell.textContent = "No customers found.";

        row.appendChild(cell);
        customerTableBody.appendChild(row);

        return;
    }

    customerList.forEach(function (customer) {

        const row = document.createElement("tr");

        const values = [
            customer.id,
            customer.fullName,
            customer.phone || customer.phoneNumber || "-",
            customer.email || ""
        ];

        values.forEach(function (value) {

            const cell = document.createElement("td");
            cell.textContent = value ?? "-";
            row.appendChild(cell);

        });

        const actionCell = document.createElement("td");

        const editButton = document.createElement("button");

        editButton.textContent = "Edit";
        editButton.className = "edit-btn";

        editButton.addEventListener("click", function () {
            editCustomer(customer.id);
        });

        const deleteButton = document.createElement("button");

        deleteButton.textContent = "Delete";
        deleteButton.className = "delete-btn";

        deleteButton.addEventListener("click", function () {
            deleteCustomer(customer.id);
        });

        actionCell.appendChild(editButton);
        actionCell.appendChild(deleteButton);

        row.appendChild(actionCell);

        customerTableBody.appendChild(row);

    });

}


// Update customer count

function updateCustomerCount() {

    document.getElementById("customerCount").innerText =
        customers.length;

    document.getElementById("registeredCount").innerText =
        customers.length;

}


// Open add customer form

document.getElementById("addCustomerBtn")
    .addEventListener("click", function () {

        customerForm.reset();

        document.getElementById("customerId").value = "";

        document.getElementById("formTitle").innerText =
            "Add New Customer";

        document.getElementById("saveBtn").innerText =
            "Save Customer";

        formMessage.innerText = "";

        customerFormCard.style.display = "block";

    });


// Add or update customer

customerForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    const id = document.getElementById("customerId").value;

    const customer = {

        fullName: document.getElementById("fullName").value.trim(),

        phone: document.getElementById("phoneNumber").value.trim(),

        email: document.getElementById("email").value.trim()

    };

    if (!customer.fullName || !customer.phone) {

        formMessage.style.color = "red";
        formMessage.innerText = "Please enter all required details.";

        return;

    }

    try {

        let response;

        if (id) {

            // Update customer

            response = await fetch(`${API_URL}/update/${id}`, {

                method: "PUT",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(customer)

            });

        }
        else {

            // Insert customer

            response = await fetch(`${API_URL}/insert`, {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(customer)

            });

        }

        if (!response.ok) {
            throw new Error("Customer operation failed");
        }

        alert(id ? "Customer updated successfully!" :
            "Customer added successfully!");

        customerForm.reset();

        document.getElementById("customerId").value = "";

        customerFormCard.style.display = "none";

        loadCustomers();

    }
    catch (error) {

        formMessage.style.color = "red";

        formMessage.innerText =
            "Unable to save customer. Check your backend API.";

        console.error(error);

    }

});


// Edit customer

function editCustomer(id) {

    const customer = customers.find(function (item) {
        return String(item.id) === String(id);
    });

    if (!customer) return;

    document.getElementById("customerId").value = customer.id;

    document.getElementById("fullName").value =
        customer.fullName || "";

    document.getElementById("phoneNumber").value =
        customer.phone || customer.phoneNumber || "";

    document.getElementById("email").value =
        customer.email || "";

    document.getElementById("formTitle").innerText =
        "Update Customer";

    document.getElementById("saveBtn").innerText =
        "Update Customer";

    formMessage.innerText = "";

    customerFormCard.style.display = "block";

    customerFormCard.scrollIntoView({
        behavior: "smooth"
    });

}


// Delete customer

async function deleteCustomer(id) {

    const confirmDelete = confirm(
        "Are you sure you want to delete this customer?"
    );

    if (!confirmDelete) return;

    try {

        const response = await fetch(`${API_URL}/delete/${id}`, {

            method: "DELETE"

        });

        if (!response.ok) {
            throw new Error("Unable to delete customer");
        }

        alert("Customer deleted successfully!");

        loadCustomers();

    }
    catch (error) {

        alert("Unable to delete customer. Check your backend API.");

        console.error(error);

    }

}


// Cancel form

document.getElementById("cancelBtn")
    .addEventListener("click", function () {

        customerForm.reset();

        document.getElementById("customerId").value = "";

        customerFormCard.style.display = "none";

        formMessage.innerText = "";

    });


// Search customers

document.getElementById("searchCustomer")
    .addEventListener("input", function () {

        const searchValue = this.value.toLowerCase();

        const filteredCustomers = customers.filter(function (customer) {

            return (

                String(customer.id ?? "").toLowerCase().includes(searchValue) ||

                (customer.fullName || "").toLowerCase().includes(searchValue) ||

                String(customer.phone || customer.phoneNumber || "")
                    .toLowerCase().includes(searchValue) ||

                (customer.email || "").toLowerCase().includes(searchValue)

            );

        });

        displayCustomers(filteredCustomers);

    });
