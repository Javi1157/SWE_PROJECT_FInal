async function loadMachines() {

    const machineSelect = document.getElementById("machine");

    try {
        const response = await fetch("http://localhost:8080/api/machines");
        const machines = await response.json();

        machineSelect.innerHTML = "";

        let washerCount = 0;
        let dryerCount = 0;

        machines.forEach(function(machine) {

            let machineName;

            if (machine.machineType === "washer") {
                washerCount++;
                machineName = "Washer " + washerCount;
            } else {
                dryerCount++;
                machineName = "Dryer " + dryerCount;
            }

            const option = document.createElement("option");
            option.value = machine.machineId;
            option.textContent = machineName;

            machineSelect.appendChild(option);
        });

    } catch (error) {
        machineSelect.innerHTML = "<option value=''>Could not load machines</option>";
    }
}

loadMachines();


document.getElementById("reportForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const userId = localStorage.getItem("userId");
    const machineId = document.getElementById("machine").value;
    const issue = document.querySelector('input[name="issue"]:checked').value;
    const details = document.getElementById("details").value;
    const message = document.getElementById("message");

    if (!userId) {
        message.textContent = "Please log in first.";
        return;
    }

    if (!machineId) {
        message.textContent = "Please select a machine.";
        return;
    }

    try {
        const response = await fetch("http://localhost:8080/api/reports/create", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                userId: Number(userId),
                machineId: Number(machineId),
                issueType: issue,
                details: details
            })
        });

        const result = await response.text();

        message.textContent = result;

        if (response.ok) {
            document.getElementById("reportForm").reset();
        }

    } catch (error) {
        message.textContent = "Could not connect to the server.";
    }
});
