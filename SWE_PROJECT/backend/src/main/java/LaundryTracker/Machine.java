package LaundryTracker;

public class Machine {

    private int machineId;
    private String machineType;
    private String status;

    public Machine(int machineId, String machineType, String status) {
        this.machineId = machineId;
        this.machineType = machineType;
        this.status = status;
    }

    public int getMachineId() {
        return machineId;
    }

    public String getMachineType() {
        return machineType;
    }

    public String getStatus() {
        return status;
    }
}