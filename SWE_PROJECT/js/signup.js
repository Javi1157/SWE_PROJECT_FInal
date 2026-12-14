document.getElementById("signupForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const name = document.getElementById("name").value;
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;
    const confirm = document.getElementById("confirm").value;
    const message = document.getElementById("message");

    if (password !== confirm) {
        message.textContent = "Passwords do not match";
        return;
    }

    try {
        const response = await fetch("http://localhost:8080/api/users/register", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                name: name,
                email: email,
                password: password
            })
        });

        const result = await response.text();

        message.textContent = result;

        if (response.ok && result === "User registered successfully") {
            document.getElementById("signupForm").reset();
        }

    } catch (error) {
        message.textContent = "Could not connect to the server";
    }
});
