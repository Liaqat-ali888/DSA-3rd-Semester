package lifelink;

public class Request {
    int id;
    int customerId;
    String type;
    String bloodGroup;
    String city;
    int units;
    String status;

    public Request(int id, int customerId, String type, String bloodGroup,
                   String city, int units, String status) {
        this.id = id;
        this.customerId = customerId;
        this.type = type;
        this.bloodGroup = bloodGroup;
        this.city = city;
        this.units = units;
        this.status = status;
    }

    public Request(int id, int customerId, String type, String bloodGroup,
                   String city, int units) {
        this(id, customerId, type, bloodGroup, city, units, "PENDING");
    }
}
