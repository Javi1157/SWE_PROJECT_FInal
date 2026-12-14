async function loadReports() {

    const reportsDiv = document.getElementById("reports");

    try {
        const response = await fetch("http://localhost:8080/api/reports/all");
        const reports = await response.json();

        // Load machines so we can match database IDs to display names
        const machineResponse = await fetch("http://localhost:8080/api/machines");
        const machines = await machineResponse.json();

        reportsDiv.innerHTML = "";

        if (reports.length === 0) {
            reportsDiv.innerHTML = "<p>No reports have been submitted.</p>";
            return;
        }

        reports.forEach(function(report) {

            const reportCard = document.createElement("div");

            reportCard.className = "card";

            const machine = machines.find(function(machine) {
                return machine.machineId === report.machine_id;
            });

            let machineName = "Unknown machine";

            if (machine) {
                if (machine.machineType === "washer") {
                    machineName = "Washer " + machine.machineId;
                } else {
                    machineName = "Dryer " + (machine.machineId + 9);
                }
            }

            reportCard.innerHTML = `
                <p><strong>Report ID:</strong> ${report.report_id}</p>
                <p><strong>Machine:</strong> ${machineName}</p>
                <p><strong>Issue:</strong> ${report.issue_type}</p>
                <p><strong>Details:</strong> ${report.details}</p>
                <p><strong>Status:</strong> ${report.status}</p>

                ${report.status === "pending"
                    ? `<button class="btn btn-primary" onclick="resolveReport(${report.report_id})">
                           Resolve
                       </button>`
                    : ""}
            `;

            reportsDiv.appendChild(reportCard);
        });

    } catch (error) {
        reportsDiv.innerHTML = "<p>Could not load reports.</p>";
    }
}


// Load all machines into the dropdown
async function loadMachines() {

    const machineSelect = document.getElementById("machine");

    try {
        const response = await fetch("http://localhost:8080/api/machines");
        const machines = await response.json();

        machineSelect.innerHTML = "<option value=''>Choose a machine</option>";

        let washerCount = 0;
        let dryerCount = 12;

        machines.forEach(function(machine) {

            const option = document.createElement("option");

            option.value = machine.machineId;

            if (machine.machineType === "washer") {
                washerCount++;
                option.textContent = "Washer " + washerCount;
            } else {
                dryerCount++;
                option.textContent = "Dryer " + dryerCount;
            }

            machineSelect.appendChild(option);
        });

    } catch (error) {
        machineSelect.innerHTML = "<option value=''>Could not load machines</option>";
    }
}


// Update a machine's status
async function updateMachineStatus() {

    const machineId = document.getElementById("machine").value;
    const status = document.getElementById("status").value;
    const message = document.getElementById("message");

    if (!machineId) {
        message.textContent = "Please select a machine.";
        return;
    }

    try {
        const response = await fetch(
            "http://localhost:8080/api/reports/machine-status/" + machineId + "/" + status,
            {
                method: "PUT"
            }
        );

        const result = await response.text();

        message.textContent = result;

    } catch (error) {
        message.textContent = "Could not connect to the server.";
    }
}


// Mark a report as resolved
async function resolveReport(reportId) {

    try {
        const response = await fetch(
            "http://localhost:8080/api/reports/resolve/" + reportId,
            {
                method: "PUT"
            }
        );

        const result = await response.text();

        alert(result);

        if (response.ok) {
            loadReports();
        }

    } catch (error) {
        alert("Could not resolve report.");
    }
}

loadReports();
loadMachines();