function checkLogin() {

    const userId = localStorage.getItem("userId");

    if (!userId) {
        window.location.replace("login.html");
    }
}

// Check login when the page opens
checkLogin();

// Check again when returning to the page
window.addEventListener("pageshow", checkLogin);