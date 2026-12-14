const userId = localStorage.getItem("userId");

let previousCount = null;

async function loadNotificationCount() {

    const notifCount = document.getElementById("notifCount");

    if (!notifCount) {
        return;
    }

    if (!userId) {
        notifCount.textContent = "0";
        return;
    }

    try {
        const response = await fetch(
            `http://localhost:8080/api/notifications/count/${userId}`
        );

        const count = await response.json();

        notifCount.textContent = count;

        // Check whether a new notification arrived
        if (previousCount !== null && count > previousCount) {
            alert("You have a new notification!");
        }

        previousCount = count;

    } catch (error) {
        console.error("Could not load notification count:", error);
    }
}

// Check immediately when the page loads
loadNotificationCount();

setInterval(loadNotificationCount, 5000);