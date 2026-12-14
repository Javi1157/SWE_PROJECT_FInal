document.getElementById("loginForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;
    const message = document.getElementById("message");

    try {
        const response = await fetch("http://localhost:8080/api/users/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                email: email,
                password: password
            })
        });

        const result = await response.json();

        message.textContent = result.message;

        if (response.ok && result.message === "Login successful") {
            localStorage.setItem("userId", result.userId);
            window.location.href = "machine.html";
        }
    } catch (error) {
        message.textContent = "Could not connect to the server";
    }
});
