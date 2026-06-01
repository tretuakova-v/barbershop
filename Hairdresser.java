import java.util.ArrayList;

public class Hairdresser {
    private int id;
    private String name;
    private String level;
    private int[] skills;
    private int skillCount;
    private ArrayList<Client> queue;
    private boolean isBusy;
    private int remainingTime;
    private int totalIdleTime;
    private int idleStartTime;
    private double earnings;
    private double currentPrice;
    private String currentCategory;
    private int daysUntilWork;
    private int workDaysCounter;

    public Hairdresser(int id, String name, String level, int startDay) {
        this.id = id;
        this.name = name;
        this.level = level;
        this.skills = new int[50];
        this.skillCount = 0;
        this.queue = new ArrayList<>();
        this.isBusy = false;
        this.remainingTime = 0;
        this.totalIdleTime = 0;
        this.idleStartTime = 0;
        this.earnings = 0;
        this.daysUntilWork = startDay;
        this.workDaysCounter = 0;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getLevel() { return level; }
    public int[] getSkills() { return skills; }
    public int getSkillCount() { return skillCount; }
    public ArrayList<Client> getQueue() { return queue; }
    public boolean isBusy() { return isBusy; }
    public int getRemainingTime() { return remainingTime; }
    public int getTotalIdleTime() { return totalIdleTime; }
    public int getIdleStartTime() { return idleStartTime; }
    public double getEarnings() { return earnings; }
    public double getCurrentPrice() { return currentPrice; }
    public String getCurrentCategory() { return currentCategory; }
    public int getDaysUntilWork() { return daysUntilWork; }
    public void setDaysUntilWork(int daysUntilWork) { this.daysUntilWork = daysUntilWork; }

    public void addSkill(int serviceId) {
        skills[skillCount] = serviceId;
        skillCount++;
    }

    public boolean canPerform(int serviceId) {
        for (int i = 0; i < skillCount; i++) {
            if (skills[i] == serviceId) return true;
        }
        return false;
    }

    public boolean isWorkingToday() {
        return daysUntilWork == 0;
    }

    public void nextDayUpdate() {
        if (daysUntilWork == 0) {
            workDaysCounter++;
            if (workDaysCounter >= 3) {
                daysUntilWork = 1;
                workDaysCounter = 0;
            } else {
                daysUntilWork = 0;
            }
        } else {
            daysUntilWork--;
        }
    }

    public void startService(Client client, int currentTime, double price, int duration, String category) {
        this.isBusy = true;
        this.remainingTime = duration;
        this.currentPrice = price;
        this.currentCategory = category;
    }

    public boolean updateService() {
        if (isBusy) {
            remainingTime--;
            if (remainingTime <= 0) {
                isBusy = false;
                earnings += currentPrice;
                return true;
            }
        }
        return false;
    }

    public void startIdle(int currentTime) {
        if (!isBusy && idleStartTime == 0) {
            idleStartTime = currentTime;
        }
    }

    public void endIdle(int currentTime) {
        if (idleStartTime > 0) {
            totalIdleTime += (currentTime - idleStartTime);
            idleStartTime = 0;
        }
    }

    public int getIdleTime() { return totalIdleTime; }
}