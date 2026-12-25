package lifelink;

/** Blood stock: a linked list for display and a BST index for fast (group, city) lookup. */
public class Inventory {
    private Stock head;
    private final InventoryBST index = new InventoryBST();

    public void addBlood(String group, String city, int units) {
        Stock existing = searchBlood(group, city);
        if (existing != null) {
            existing.units += units;
        } else {
            Stock newStock = new Stock(group, city, units);
            if (head == null) head = newStock;
            else {
                Stock current = head;
                while (current.next != null) current = current.next;
                current.next = newStock;
            }
            index.insert(group, city, newStock);
        }
    }

    public Stock searchBlood(String group, String city) {
        return index.search(group, city);
    }

    /** Lists available stock of a blood group. A non-empty city uses the BST index. */
    public void searchByGroup(String group, String city) {
        boolean found = false;
        if (city != null && city.length() > 0) {
            Stock s = index.search(group, city);
            if (s != null && s.units > 0) {
                print(s);
                found = true;
            }
        } else {
            Stock current = head;
            while (current != null) {
                if (TextUtil.same(current.bloodGroup, group) && current.units > 0) {
                    print(current);
                    found = true;
                }
                current = current.next;
            }
        }
        if (!found) System.out.println("No available blood found.");
    }

    private void print(Stock s) {
        System.out.println("Blood Group: " + s.bloodGroup + " | City: " + s.city + " | Units: " + s.units);
    }

    public int totalUnits(String group) {
        int total = 0;
        Stock current = head;
        while (current != null) {
            if (TextUtil.same(current.bloodGroup, group)) total += current.units;
            current = current.next;
        }
        return total;
    }

    public void displayInventory() {
        if (head == null) {
            System.out.println("Inventory is empty.");
            return;
        }
        Stock current = head;
        System.out.println("\n--- BLOOD INVENTORY ---");
        while (current != null) {
            System.out.println(current.bloodGroup + " | " + current.city
                    + " | Units: " + current.units);
            current = current.next;
        }
    }

    public boolean removeBlood(String group, String city, int units) {
        Stock stock = searchBlood(group, city);
        if (stock != null && stock.units >= units) {
            stock.units -= units;
            return true;
        }
        return false;
    }
}
