async function loadBookingCount() {

    const userId = localStorage.getItem("userId");
    const bookingLimit = document.getElementById("bookingLimit");

    if (!userId) {
        bookingLimit.textContent = "Please log in to view your bookings.";
        return;
    }

    try {
        const response = await fetch(
            "http://localhost:8080/api/bookings/user/" + userId
        );

        const bookings = await response.json();

        const activeBookings = bookings.filter(function(booking) {
            return booking.status === "active";
        });

        const remaining = 2 - activeBookings.length;

        bookingLimit.textContent =
            "You currently have " + remaining + " of 2 allowed bookings left.";

    } catch (error) {
        bookingLimit.textContent = "Could not load your booking count.";
    }
}


// Load available machines
async function loadMachines() {

    const washerSelect = document.getElementById("washer");
    const dryerSelect = document.getElementById("dryer");

    try {
        const response = await fetch("http://localhost:8080/api/machines");

        if (!response.ok) {
            throw new Error("Could not load machines");
        }

        const machines = await response.json();

        washerSelect.innerHTML = "";
        dryerSelect.innerHTML = "";

        let washerCount = 0;
        let dryerCount = 12;

        machines.forEach(function(machine) {

            if (machine.status !== "maintenance") {

                let option = document.createElement("option");

                if (machine.machineType === "washer") {
                    washerCount++;
                    option.value = machine.machineId;
                    option.textContent = "Washer " + washerCount;
                    washerSelect.appendChild(option);
                } else {
                    dryerCount++;
                    option.value = machine.machineId;
                    option.textContent = "Dryer " + dryerCount;
                    dryerSelect.appendChild(option);
                }
            }
        });

        if (washerSelect.options.length === 0) {
            washerSelect.innerHTML = "<option value=''>No washers available</option>";
        }

        if (dryerSelect.options.length === 0) {
            dryerSelect.innerHTML = "<option value=''>No dryers available</option>";
        }

        const selectedMachine = new URLSearchParams(window.location.search).get("machineId");

        if (selectedMachine) {
            if (washerSelect.querySelector("option[value='" + selectedMachine + "']")) {
                washerSelect.value = selectedMachine;
            } else if (dryerSelect.querySelector("option[value='" + selectedMachine + "']")) {
                dryerSelect.value = selectedMachine;
            }
        }

    } catch (error) {
        washerSelect.innerHTML = "<option value=''>Could not load washers</option>";
        dryerSelect.innerHTML = "<option value=''>Could not load dryers</option>";
    }
}


// Load page information
loadMachines();
loadBookingCount();


// Submit booking
document.getElementById("bookingForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const message = document.getElementById("message");
    const userId = localStorage.getItem("userId");

    if (!userId) {
        message.textContent = "Please log in first.";
        return;
    }

    const startValue = document.getElementById("start").value;

    if (!startValue) {
        message.textContent = "Please select a start time.";
        return;
    }

    const startDate = new Date(startValue);
    const selectedLength = document.querySelector('input[name="length"]:checked');

    let endDate = new Date(startDate);

    if (selectedLength.value === "custom") {

        const customEnd = document.getElementById("custom-end").value;

        if (!customEnd) {
            message.textContent = "Please select a custom end time.";
            return;
        }

        const [hours, minutes] = customEnd.split(":");
        endDate.setHours(Number(hours), Number(minutes));

        if (endDate <= startDate) {
            endDate.setDate(endDate.getDate() + 1);
        }

    } else {
        endDate.setMinutes(endDate.getMinutes() + Number(selectedLength.value));
    }

    function formatDate(date) {
        return date.getFullYear() + "-" +
            String(date.getMonth() + 1).padStart(2, "0") + "-" +
            String(date.getDate()).padStart(2, "0") + "T" +
            String(date.getHours()).padStart(2, "0") + ":" +
            String(date.getMinutes()).padStart(2, "0") + ":00";
    }

    const startTime = formatDate(startDate);
    const endTime = formatDate(endDate);

    const kind = document.querySelector('input[name="kind"]:checked');

    let machineIds = [];

    if (kind.id === "k-washer" || kind.id === "k-both") {
        machineIds.push(document.getElementById("washer").value);
    }

    if (kind.id === "k-dryer" || kind.id === "k-both") {
        machineIds.push(document.getElementById("dryer").value);
    }

    if (machineIds.some(id => !id)) {
        message.textContent = "Please select an available machine.";
        return;
    }

    try {

        for (let machineId of machineIds) {

            const response = await fetch("http://localhost:8080/api/bookings/create", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    userId: Number(userId),
                    machineId: Number(machineId),
                    startTime: startTime,
                    endTime: endTime
                })
            });

            const result = await response.text();

            if (!response.ok || result !== "Booking successful") {
                message.textContent = result;
                return;
            }
        }

        message.textContent = "Booking successful!";

        // Update the booking count after a successful booking
        loadBookingCount();

    } catch (error) {
        message.textContent = "Could not connect to the server.";
    }
});