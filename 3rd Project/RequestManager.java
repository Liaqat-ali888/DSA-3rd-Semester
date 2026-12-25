package lifelink;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Request workflow. Every change is saved to MySQL first; the in-memory
 * Queue, Linked List, BST and Stack are updated only after the save succeeds.
 */
public class RequestManager {
    private static final String[] STATUSES = {"PENDING", "APPROVED", "OFFERED", "FULFILLED", "REJECTED", "CANCELLED"};
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Request[] requests = new Request[100];
    private int count = 0;
    private final RequestQueue queue = new RequestQueue();
    private final Inventory inventory = new Inventory();
    private final ActivityStack history = new ActivityStack();
    private final DataDAO dao = new DataDAO();

    public RequestManager() {
        loadSavedData();
    }

    private void loadSavedData() {
        Request[] saved = dao.loadRequests();
        if (saved != null) {
            for (int i = 0; i < saved.length; i++) {
                store(saved[i]);
                if (TextUtil.same(saved[i].status, "PENDING")) queue.enqueue(saved[i]);
            }
        }
        dao.loadInventory(inventory);
        String[] log = dao.loadHistory();
        if (log != null) for (int i = 0; i < log.length; i++) history.push(log[i]);
    }

    private void store(Request request) {
        if (count == requests.length) {
            Request[] bigger = new Request[requests.length * 2];
            for (int i = 0; i < count; i++) bigger[i] = requests[i];
            requests = bigger;
        }
        requests[count++] = request;
    }

    private void remember(String message) {
        history.push(LocalDateTime.now().format(STAMP) + " | " + message);
    }

    public void createRequest(Customer customer, String type) {
        String group = Input.bloodGroup("Blood group (A+, O-, etc.): ");
        String city = Input.city("City: ");
        int units = Input.units("Units (1-20): ");
        String label = TextUtil.same(type, "DONATION") ? "Donation" : "Blood request";
        String message = label + " #{id} created by " + customer.getName();
        int id = dao.insertRequest(customer.getId(), type, group, city, units, message);
        if (id < 0) {
            System.out.println("The request was not saved. Please try again.");
            return;
        }
        Request request = new Request(id, customer.getId(), type, group, city, units);
        store(request);
        queue.enqueue(request);
        remember(message.replace("{id}", String.valueOf(id)));
        System.out.println("Request submitted. ID: " + id + " | Status: PENDING");
    }

    public void processNextRequest() {
        Request request = queue.peek();
        if (request == null) {
            System.out.println("No pending requests.");
            return;
        }
        System.out.println("\nRequest ID: " + request.id);
        System.out.println("Customer ID: " + request.customerId);
        System.out.println("Type: " + request.type + " | Blood: " + request.bloodGroup);
        System.out.println("City: " + request.city + " | Units: " + request.units);
        System.out.println("Current status: " + request.status);
        boolean approve = Input.yesNo("Approve this request? (Y/N): ");

        if (!approve) {
            finish(request, "REJECTED", "Request #" + request.id + " rejected by admin.");
            System.out.println("Request rejected.");
            return;
        }

        if (TextUtil.same(request.type, "DONATION")) {
            String message = "Donation #" + request.id + " approved.";
            if (dao.approveDonation(request.id, request.bloodGroup, request.city, request.units, message)) {
                inventory.addBlood(request.bloodGroup, request.city, request.units);
                request.status = "APPROVED";
                queue.dequeue();
                remember(message);
                System.out.println("Donation approved and inventory updated.");
            } else {
                System.out.println("The donation was not saved. It stays pending.");
            }
        } else {
            Stock stock = inventory.searchBlood(request.bloodGroup, request.city);
            if (stock != null && stock.units >= request.units) {
                if (finish(request, "OFFERED", "Blood offer sent for request #" + request.id))
                    System.out.println("Blood available. Customer can accept the offer.");
            } else {
                if (finish(request, "REJECTED", "Request #" + request.id + " rejected: insufficient stock."))
                    System.out.println("Insufficient blood inventory. Request rejected.");
            }
        }
    }

    /** Saves a status change for the request at the front of the queue, then updates memory. */
    private boolean finish(Request request, String status, String message) {
        if (!dao.setStatus(request.id, status, message)) {
            System.out.println("The change was not saved. The request stays pending.");
            return false;
        }
        request.status = status;
        queue.dequeue();
        remember(message);
        return true;
    }

    public void viewAllRequests() {
        if (count == 0) {
            System.out.println("No requests found.");
            return;
        }
        for (int i = 0; i < count; i++) printRequest(requests[i]);
    }

    public void viewCustomerRequests(Customer customer) {
        boolean found = false;
        for (int i = 0; i < count; i++) {
            if (requests[i].customerId == customer.getId()) {
                printRequest(requests[i]);
                found = true;
            }
        }
        if (!found) System.out.println("You have no requests.");
    }

    private void printRequest(Request r) {
        System.out.println("ID: " + r.id + " | Type: " + r.type + " | Blood: "
                + r.bloodGroup + " | City: " + r.city + " | Units: " + r.units
                + " | Status: " + r.status);
    }

    public void confirmBlood(Customer customer) {
        int id = Input.number("Enter offered Request ID: ");
        Request request = null;
        for (int i = 0; i < count; i++) {
            if (requests[i].id == id && requests[i].customerId == customer.getId()) {
                request = requests[i];
                break;
            }
        }
        if (request == null) {
            System.out.println("Request not found.");
            return;
        }
        if (!TextUtil.same(request.status, "OFFERED")) {
            System.out.println("This request has no active blood offer.");
            return;
        }
        if (Input.yesNo("Accept blood offer? (Y/N): ")) {
            String message = "Request #" + request.id + " completed for " + customer.getName();
            int result = dao.fulfillRequest(request.id, request.bloodGroup, request.city, request.units, message);
            if (result == 1) {
                inventory.removeBlood(request.bloodGroup, request.city, request.units);
                request.status = "FULFILLED";
                remember(message);
                System.out.println("Confirmation successful. Inventory updated.");
            } else if (result == 0) {
                String rejected = "Request #" + request.id + " rejected: stock no longer available.";
                if (dao.setStatus(request.id, "REJECTED", rejected)) {
                    request.status = "REJECTED";
                    remember(rejected);
                }
                System.out.println("Requested stock is no longer available.");
            } else {
                System.out.println("The confirmation was not saved. Please try again.");
            }
        } else {
            String message = "Customer cancelled offer #" + request.id;
            if (dao.setStatus(request.id, "CANCELLED", message)) {
                request.status = "CANCELLED";
                remember(message);
                System.out.println("Offer declined.");
            } else {
                System.out.println("The change was not saved. Please try again.");
            }
        }
    }

    public void searchBlood() {
        String group = Input.bloodGroup("Enter blood group: ");
        String city = Input.text("City (press Enter for all cities): ");
        if (city.length() > 0) city = TextUtil.title(city);
        inventory.searchByGroup(group, city);
    }

    public void showSummary() {
        System.out.println("\n--- SUMMARY REPORT ---");
        System.out.println("Total requests: " + count);
        int donations = 0, bloodRequests = 0;
        for (int i = 0; i < count; i++) {
            if (TextUtil.same(requests[i].type, "DONATION")) donations++;
            else bloodRequests++;
        }
        System.out.println("Donations: " + donations + " | Blood requests: " + bloodRequests);
        System.out.println("By status:");
        for (int s = 0; s < STATUSES.length; s++) {
            int n = 0;
            for (int i = 0; i < count; i++)
                if (TextUtil.same(requests[i].status, STATUSES[s])) n++;
            System.out.println("  " + STATUSES[s] + ": " + n);
        }
        System.out.println("Blood in stock (units):");
        for (int g = 0; g < Validator.BLOOD_GROUPS.length; g++)
            System.out.println("  " + Validator.BLOOD_GROUPS[g] + ": " + inventory.totalUnits(Validator.BLOOD_GROUPS[g]));
    }

    public void showInventory() { inventory.displayInventory(); }
    public void showHistory() { history.display(); }
}
