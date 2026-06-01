public class Service {
    private int id;
    private String name;
    private int duration;
    private double price;
    private String category;

    public Service(int id, String name, int duration, double price, String category) {
        this.id = id;
        this.name = name;
        this.duration = duration;
        this.price = price;
        this.category = category;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getDuration() { return duration; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
}