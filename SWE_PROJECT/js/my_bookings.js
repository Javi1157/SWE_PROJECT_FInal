async function loadBookings() {

    const userId = localStorage.getItem("userId");

    const activeBookings = document.getElementById("activeBookings");
    const pastBookings = document.getElementById("pastBookings");
    const activeCount = document.getElementById("activeCount");

    if (!userId) {
        activeBookings.innerHTML = "<tr><td colspan='5'>Please log in first.</td></tr>";
        return;
    }

    try {
        const response = await fetch("http://localhost:8080/api/bookings/user/" + userId);

        if (!response.ok) {
            throw new Error("Could not load bookings");
        }

        const bookings = await response.json();

        const machineResponse = await fetch("http://localhost:8080/api/machines");
        const machines = await machineResponse.json();

        activeBookings.innerHTML = "";
        pastBookings.innerHTML = "";

        let activeTotal = 0;

        bookings.forEach(function(booking) {

            const machine = machines.find(function(machine) {
                return machine.machineId === booking.machineId;
            });

            let machineName = "Machine " + booking.machineId;

            if (machine) {
                machineName = machine.machineType + " " + booking.machineId;
            }

            const start = new Date(booking.startTime);
            const end = new Date(booking.endTime);

            const date = start.toLocaleDateString();
            const startTime = start.toLocaleTimeString([], {hour: "numeric", minute: "2-digit"});
            const endTime = end.toLocaleTimeString([], {hour: "numeric", minute: "2-digit"});

            const time = startTime + " – " + endTime;

            const row = document.createElement("tr");

            row.innerHTML = `
                <td>${machineName}</td>
                <td>${date}</td>
                <td>${time}</td>
                <td>${booking.status}</td>
                <td class="actions">
                    ${booking.status === "active"
                    ? `
                        <button class="btn btn-secondary btn-small" onclick="editBooking(${booking.bookingId})">Edit</button>
                        <button class="btn btn-danger btn-small" onclick="cancelBooking(${booking.bookingId})">Cancel</button>
                    `
                    : ""}
                </td>
            `;

            if (booking.status === "active") {
                activeTotal++;
                activeBookings.appendChild(row);
            } else {
                pastBookings.appendChild(row);
            }

        });

        activeCount.textContent = "Active Bookings (" + activeTotal + " of 2)";

        if (activeTotal === 0) {
            activeBookings.innerHTML = "<tr><td colspan='5'>You have no active bookings.</td></tr>";
        }

        if (pastBookings.innerHTML === "") {
            pastBookings.innerHTML = "<tr><td colspan='4'>No past bookings.</td></tr>";
        }

    } catch (error) {
        activeBookings.innerHTML = "<tr><td colspan='5'>Could not load bookings.</td></tr>";
    }
}


// Load unread notifications from the backend
async function loadNotifications() {

    const userId = localStorage.getItem("userId");
    const notificationList = document.getElementById("notificationList");
    const notifCount = document.getElementById("notifCount");

    if (!userId) {
        notificationList.innerHTML = "<p>Please log in to see notifications.</p>";
        return;
    }

    try {
        const response = await fetch(
            "http://localhost:8080/api/notifications/user/" + userId
        );

        if (!response.ok) {
            throw new Error("Could not load notifications");
        }

        const notifications = await response.json();

        // Only display notifications that have not been read
        const unreadNotifications = notifications.filter(function(notification) {
            return notification.is_read == 0;
        });

        notificationList.innerHTML = "";

        if (notifCount) {
            notifCount.textContent = unreadNotifications.length;
        }

        if (unreadNotifications.length === 0) {
            notificationList.innerHTML = "<p>No unread notifications.</p>";
            return;
        }

        unreadNotifications.forEach(function(notification) {

            const notificationDiv = document.createElement("div");
            notificationDiv.className = "notification";

            notificationDiv.innerHTML = `
                <span>${notification.message}</span>
            `;

            notificationList.appendChild(notificationDiv);
        });

    } catch (error) {
        notificationList.innerHTML = "<p>Could not load notifications.</p>";
        console.error("Notification error:", error);
    }
}


// Clear notifications by marking them as read
async function clearNotifications() {

    const userId = localStorage.getItem("userId");

    if (!userId) {
        alert("Please log in first.");
        return;
    }

    try {
        const response = await fetch(
            "http://localhost:8080/api/notifications/read/" + userId,
            {
                method: "PUT"
            }
        );

        if (!response.ok) {
            throw new Error("Could not clear notifications");
        }

        // Reload the notification section
        loadNotifications();

        // Update the navigation notification count
        if (typeof loadNotificationCount === "function") {
            loadNotificationCount();
        }

    } catch (error) {
        alert("Could not clear notifications.");
    }
}


// Connect the Clear Notifications button
document.getElementById("clearNotifications").addEventListener("click", clearNotifications);


loadBookings();
loadNotifications();


// Cancel an existing booking
async function cancelBooking(bookingId) {

    const userId = localStorage.getItem("userId");

    if (!confirm("Are you sure you want to cancel this booking?")) {
        return;
    }

    try {
        const response = await fetch(
            "http://localhost:8080/api/bookings/cancel/" + bookingId + "/" + userId,
            {
                method: "PUT"
            }
        );

        if (response.ok) {
            alert("Booking cancelled.");
            loadBookings();
        } else {
            alert("Could not cancel booking.");
        }

    } catch (error) {
        alert("Could not connect to the server.");
    }
}


// Edit an existing booking
async function editBooking(bookingId) {

    const userId = localStorage.getItem("userId");

    try {
        const response = await fetch(
            "http://localhost:8080/api/bookings/user/" + userId
        );

        const bookings = await response.json();

        const booking = bookings.find(function(item) {
            return item.bookingId === bookingId;
        });

        if (!booking) {
            alert("Booking not found.");
            return;
        }

        const machineResponse = await fetch("http://localhost:8080/api/machines");
        const machines = await machineResponse.json();

        let machineOptions = machines.map(function(machine) {
            return machine.machineId + " - " + machine.machineType;
        }).join("\n");

        const machineId = prompt(
            "Choose a machine by entering its ID:\n" + machineOptions,
            booking.machineId
        );

        if (machineId === null) return;

        const startTime = prompt(
            "Enter the new start time (YYYY-MM-DDTHH:mm):",
            booking.startTime.substring(0, 16)
        );

        if (startTime === null) return;

        const endTime = prompt(
            "Enter the new end time (YYYY-MM-DDTHH:mm):",
            booking.endTime.substring(0, 16)
        );

        if (endTime === null) return;

        const updateResponse = await fetch(
            "http://localhost:8080/api/bookings/update/" + bookingId,
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    userId: Number(userId),
                    machineId: Number(machineId),
                    startTime: startTime,
                    endTime: endTime
                })
            }
        );

        const result = await updateResponse.text();

        alert(result);

        if (updateResponse.ok && result === "Booking updated successfully") {
            loadBookings();
        }

    } catch (error) {
        alert("Could not update booking.");
    }
}