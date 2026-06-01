public class Client {
    private String name;
    private String type;
    private int serviceId;
    private int maxQueueLength;
    private int arrivalTime;
    private int preferredHairdresserId;

    public Client(String name, int serviceId, int maxQueueLength) {
        this.name = name;
        this.type = "random";
        this.serviceId = serviceId;
        this.maxQueueLength = maxQueueLength;
        this.preferredHairdresserId = -1;
    }

    public Client(String name, int serviceId, int maxQueueLength, int preferredHairdresserId) {
        this.name = name;
        this.type = "regular";
        this.serviceId = serviceId;
        this.maxQueueLength = maxQueueLength;
        this.preferredHairdresserId = preferredHairdresserId;
    }

    public String getName() { return name; }
    public String getType() { return type; }
    public int getServiceId() { return serviceId; }
    public int getMaxQueueLength() { return maxQueueLength; }
    public int getArrivalTime() { return arrivalTime; }
    public int getPreferredHairdresserId() { return preferredHairdresserId; }
    public void setArrivalTime(int arrivalTime) { this.arrivalTime = arrivalTime; }

    public boolean willWait(int queueLength) { return queueLength <= maxQueueLength; }
}