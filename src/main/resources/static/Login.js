const loginForm = document.getElementById("loginForm");

const password = document.getElementById("password");

const togglePassword = document.getElementById("togglePassword");

const message = document.getElementById("message");

// Show and hide password

togglePassword.addEventListener("click", function () {

    if (password.type === "password") {
        password.type = "text";
        togglePassword.innerText = "Hide";
    }
    else {
        password.type = "password";
        togglePassword.innerText = "Show";
    }

});

// Login form validation

loginForm.addEventListener("submit", function (event) {

    event.preventDefault();

    const email = document.getElementById("email").value;

    const passwordValue = password.value;

    if (email === "" || passwordValue === "") {

        message.style.color = "red";
        message.innerText = "Please enter all details.";

        return;
    }

    message.style.color = "#123b50";

    message.innerText = "Login API connection is pending.";

});