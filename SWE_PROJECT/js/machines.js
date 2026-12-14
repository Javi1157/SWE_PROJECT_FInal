let allMachines = [];

async function loadMachines() {

    const washerGrid = document.getElementById("washerGrid");
    const dryerGrid = document.getElementById("dryerGrid");

    try {
        const response = await fetch("http://localhost:8080/api/machines");

        if (!response.ok) {
            throw new Error("Could not load machines");
        }

        allMachines = await response.json();

        // Assign permanent display names before filtering
        let washers = allMachines
            .filter(machine => machine.machineType === "washer")
            .sort((a, b) => a.machineId - b.machineId);

        let dryers = allMachines
            .filter(machine => machine.machineType === "dryer")
            .sort((a, b) => a.machineId - b.machineId);

        washers.forEach(function(machine, index) {
            machine.displayName = "Washer " + (index + 1);
        });

        dryers.forEach(function(machine, index) {
            machine.displayName = "Dryer " + (index + 13);
        });

        displayMachines(allMachines);

    } catch (error) {
        washerGrid.innerHTML = "<p>Could not load washers.</p>";
        dryerGrid.innerHTML = "<p>Could not load dryers.</p>";
    }
}


// Display machines on the page
function displayMachines(machines) {

    const washerGrid = document.getElementById("washerGrid");
    const dryerGrid = document.getElementById("dryerGrid");

    const washerHeading = document.querySelectorAll(".container h2")[0];
    const dryerHeading = document.querySelectorAll(".container h2")[1];

    washerGrid.innerHTML = "";
    dryerGrid.innerHTML = "";

    machines.forEach(function(machine) {

        let statusText;
        let statusClass;

        if (machine.status === "available") {
            statusText = "Open";
            statusClass = "badge-open";
        } else if (machine.status === "booked") {
            statusText = "Booked";
            statusClass = "badge-booked";
        } else {
            statusText = "Maintenance";
            statusClass = "badge-maintenance";
        }

        let machineCard = `
            <div class="machine">
                <h3>${machine.displayName}</h3>
                <div class="type">${machine.machineType}</div>
                <span class="badge ${statusClass}">${statusText}</span><br>
                ${machine.status !== "maintenance"
                    ? `<a href="../html/book.html?machineId=${machine.machineId}" class="btn btn-primary btn-small">Book</a>`
                    : `<button class="btn btn-small" disabled>Unavailable</button>`
                }
            </div>
        `;

        if (machine.machineType === "washer") {
            washerGrid.innerHTML += machineCard;
        } else {
            dryerGrid.innerHTML += machineCard;
        }

    });

    // Show or hide machine sections depending on the filter
    const hasWashers = machines.some(machine => machine.machineType === "washer");
    const hasDryers = machines.some(machine => machine.machineType === "dryer");

    washerHeading.style.display = hasWashers ? "" : "none";
    washerGrid.style.display = hasWashers ? "" : "none";

    dryerHeading.style.display = hasDryers ? "" : "none";
    dryerGrid.style.display = hasDryers ? "" : "none";
}


// Filter machines when a tab is clicked
function filterMachines(filter, button) {

    document.querySelectorAll(".tabs .tab").forEach(function(tab) {
        tab.classList.remove("active");
    });

    button.classList.add("active");

    let filteredMachines = allMachines;

    if (filter === "available") {
        filteredMachines = allMachines.filter(function(machine) {
            return machine.status === "available";
        });
    } else if (filter === "washer") {
        filteredMachines = allMachines.filter(function(machine) {
            return machine.machineType === "washer";
        });
    } else if (filter === "dryer") {
        filteredMachines = allMachines.filter(function(machine) {
            return machine.machineType === "dryer";
        });
    }

    displayMachines(filteredMachines);
}


// Load machines when the page opens
loadMachines();