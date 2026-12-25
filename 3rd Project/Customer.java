package lifelink;

public class Customer extends User {
    private String city;
    private int age;

    public Customer(int id, String name, String username, String password,
                    String city, int age) {
        super(id, name, username, password);
        this.city = city;
        this.age = age;
    }

    public String getCity() { return city; }
    public int getAge() { return age; }
}
