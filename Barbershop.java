import java.util.ArrayList;

public class Barbershop {
    private Hairdresser[] hairdressers;
    private Service[] services;
    private int totalTime;
    private int clientCounter;
    private boolean running;
    private int currentDay = 0;

    private double totalEarnings;
    private double beginnerEarnings;
    private double experiencedEarnings;
    private double masterEarnings;
    private double baseEarnings;
    private double ordinaryEarnings;
    private double complexEarnings;
    private double unconventionalEarnings;
    private int totalServed;
    private int totalWaitTime;
    private int totalLeft;
    private int regularLeft;
    private int randomLeft;

    private java.util.function.Consumer<String> eventConsumer;

    public void setEventConsumer(java.util.function.Consumer<String> consumer) {
        this.eventConsumer = consumer;
    }

    private void fireEvent(String event) {
        if (eventConsumer != null) eventConsumer.accept(event);
    }

    public Barbershop(Hairdresser[] hairdressers, Service[] services) {
        this.hairdressers = hairdressers;
        this.services = services;
        this.totalTime = 0;
        this.clientCounter = 1;
        this.running = true;

        this.totalEarnings = 0;
        this.beginnerEarnings = 0;
        this.experiencedEarnings = 0;
        this.masterEarnings = 0;
        this.baseEarnings = 0;
        this.ordinaryEarnings = 0;
        this.complexEarnings = 0;
        this.unconventionalEarnings = 0;
        this.totalServed = 0;
        this.totalWaitTime = 0;
        this.totalLeft = 0;
        this.regularLeft = 0;
        this.randomLeft = 0;
    }

    private Service findServiceById(int id) {
        for (Service s : services) {
            if (s.getId() == id) return s;
        }
        return null;
    }

    private void addToLeft(Client client) {
        totalLeft++;
        if (client.getType().equals("regular")) {
            regularLeft++;
        } else {
            randomLeft++;
        }
    }

    private int random(int max) {
        return (int) (Math.random() * max);
    }

    private int randomServiceId() {
        return services[random(services.length)].getId();
    }

    private int randomQueueLength() {
        return 1 + random(5);
    }

    public boolean isWorkingToday(Hairdresser h) {
        int dayIndex = currentDay % 2;
        if (dayIndex == 0) {
            return h.getId() == 1 || h.getId() == 2 || h.getId() == 3;
        } else {
            return h.getId() == 4 || h.getId() == 5 || h.getId() == 6;
        }
    }

    public void generateRandomClients() {
        if (Math.random() < 0.1) {
            boolean isRegular = Math.random() < 0.3;
            int serviceId = randomServiceId();
            int maxQueue = randomQueueLength();
            Client client;
            if (isRegular) {
                int preferred = 1 + random(hairdressers.length);
                client = new Client("Client" + clientCounter, serviceId, maxQueue, preferred);
            } else {
                client = new Client("Client" + clientCounter, serviceId, maxQueue);
            }
            clientCounter++;
            client.setArrivalTime(totalTime);
            assignClient(client);
        }
    }

    private boolean canHairdresserPerform(Hairdresser h, int serviceId) {
        for (int i = 0; i < h.getSkillCount(); i++) {
            if (h.getSkills()[i] == serviceId) return true;
        }
        return false;
    }

    private Hairdresser[] findSuitable(Client client) {
        Hairdresser[] suitable = new Hairdresser[hairdressers.length];
        int count = 0;
        for (Hairdresser h : hairdressers) {
            if (!isWorkingToday(h)) continue;
            if (!canHairdresserPerform(h, client.getServiceId())) continue;
            suitable[count++] = h;
        }
        Hairdresser[] result = new Hairdresser[count];
        for (int i = 0; i < count; i++) {
            result[i] = suitable[i];
        }
        return result;
    }

    private Hairdresser getShortestQueue(Hairdresser[] list, int len) {
        Hairdresser best = list[0];
        for (int i = 1; i < len; i++) {
            if (list[i].getQueue().size() < best.getQueue().size()) {
                best = list[i];
            }
        }
        return best;
    }

    public void assignClient(Client client) {
        Hairdresser[] suitable = findSuitable(client);
        if (suitable.length == 0) {
            fireEvent("❌ " + client.getName() + " ушёл: нет подходящих парикмахеров");
            addToLeft(client);
            return;
        }

        Hairdresser target = null;
        int pref = client.getPreferredHairdresserId();
        if (pref != -1) {
            for (Hairdresser h : suitable) {
                if (h.getId() == pref && !h.isBusy()) {
                    target = h;
                    break;
                }
            }
        }
        if (target == null) {
            for (Hairdresser h : suitable) {
                if (!h.isBusy()) {
                    target = h;
                    break;
                }
            }
        }

        if (target != null) {
            if (target.getIdleStartTime() > 0) {
                target.endIdle(totalTime);
            }
            Service s = findServiceById(client.getServiceId());
            target.startService(client, totalTime, s.getPrice(), s.getDuration(), s.getCategory());
            fireEvent("✂️ " + target.getName() + " начал обслуживать " + client.getName() + " (" + s.getName() + ")");
        } else {
            Hairdresser shortest = getShortestQueue(suitable, suitable.length);
            if (client.willWait(shortest.getQueue().size())) {
                shortest.getQueue().add(client);
                fireEvent("📋 " + client.getName() + " встал в очередь к " + shortest.getName());
            } else {
                fireEvent("❌ " + client.getName() + " ушёл: слишком большая очередь");
                addToLeft(client);
            }
        }
    }

    public void updateHairdressers() {
        for (Hairdresser h : hairdressers) {
            if (!isWorkingToday(h)) continue;

            if (!h.isBusy() && h.getQueue().isEmpty() && h.getIdleStartTime() == 0) {
                h.startIdle(totalTime);
            }

            double oldEarnings = h.getEarnings();
            boolean finished = h.updateService();

            if (finished) {
                double price = h.getEarnings() - oldEarnings;
                String level = h.getLevel();
                String cat = h.getCurrentCategory();

                totalEarnings += price;

                if (level.equals("beginner")) {
                    beginnerEarnings += price;
                }
                if (level.equals("experienced")) {
                    experiencedEarnings += price;
                }
                if (level.equals("master")) {
                    masterEarnings += price;
                }

                if (cat.equals("base")) {
                    baseEarnings += price;
                }
                if (cat.equals("ordinary")) {
                    ordinaryEarnings += price;
                }
                if (cat.equals("complex")) {
                    complexEarnings += price;
                }
                if (cat.equals("unconventional")) {
                    unconventionalEarnings += price;
                }

                fireEvent("✅ " + h.getName() + " закончил услугу (+" + String.format("%.2f", price) + " руб.)");

                if (!h.getQueue().isEmpty()) {
                    Client next = h.getQueue().get(0);
                    int wait = totalTime - next.getArrivalTime();

                    if (wait >= 120) {
                        h.getQueue().remove(0);
                        fireEvent("❌ " + next.getName() + " ушёл из очереди (ждал >120 мин)");
                        addToLeft(next);
                        continue;
                    }

                    next = h.getQueue().remove(0);
                    totalWaitTime += wait;
                    totalServed++;
                    Service s = findServiceById(next.getServiceId());
                    h.startService(next, totalTime, s.getPrice(), s.getDuration(), s.getCategory());
                    fireEvent("✂️ " + h.getName() + " начал обслуживать " + next.getName() + " из очереди (" + s.getName() + ")");
                }
            }
        }
    }

    public void nextDay() {
        currentDay++;
        for (Hairdresser h : hairdressers) {
            h.nextDayUpdate();
        }
    }

    public void stop() {
        running = false;
    }

    public boolean isRunning() {
        return running;
    }

    public int getTotalTime() {
        return totalTime;
    }

    public void simulateOneMinute() {
        if (!running) return;
        generateRandomClients();
        updateHairdressers();
        totalTime++;
        if (totalTime % 480 == 0) {
            nextDay();
        }
    }

    public void printFinalStatistics() {
        System.out.println("ИТОГОВАЯ СТАТИСТИКА");
        System.out.println("Общее время симуляции: " + totalTime + " минут");
        System.out.println("Общая выручка: " + String.format("%.2f", totalEarnings) + " руб.");
        System.out.println("Обслужено клиентов: " + totalServed);
        System.out.println("Среднее время ожидания: " + (totalServed == 0 ? 0 : String.format("%.2f", (double) totalWaitTime / totalServed)) + " мин");
        System.out.println("Ушло клиентов: " + totalLeft);
        System.out.println("  - Постоянных: " + regularLeft);
        System.out.println("  - Случайных: " + randomLeft);
    }

    public double getTotalEarnings() { return totalEarnings; }
    public double getBeginnerEarnings() { return beginnerEarnings; }
    public double getExperiencedEarnings() { return experiencedEarnings; }
    public double getMasterEarnings() { return masterEarnings; }
    public double getBaseEarnings() { return baseEarnings; }
    public double getOrdinaryEarnings() { return ordinaryEarnings; }
    public double getComplexEarnings() { return complexEarnings; }
    public double getUnconventionalEarnings() { return unconventionalEarnings; }
    public int getTotalServed() { return totalServed; }
    public int getTotalWaitTime() { return totalWaitTime; }
    public int getTotalLeft() { return totalLeft; }
    public int getRegularLeft() { return regularLeft; }
    public int getRandomLeft() { return randomLeft; }
    public double getAverageWaitingTime() {
        return totalServed == 0 ? 0 : (double) totalWaitTime / totalServed;
    }
}