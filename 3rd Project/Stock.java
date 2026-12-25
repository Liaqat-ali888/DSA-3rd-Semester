package lifelink;

public class Stock {
    String bloodGroup;
    String city;
    int units;
    Stock next;

    public Stock(String bloodGroup, String city, int units) {
        this.bloodGroup = bloodGroup;
        this.city = city;
        this.units = units;
        this.next = null;
    }
}
