package lifelink;

public class ActivityStack {
    private StackNode top;

    public void push(String activity) {
        StackNode node = new StackNode(activity);
        node.next = top;
        top = node;
    }

    public void display() {
        if (top == null) {
            System.out.println("No activity available.");
            return;
        }
        System.out.println("\n--- RECENT ACTIVITIES ---");
        StackNode current = top;
        while (current != null) {
            System.out.println(current.activity);
            current = current.next;
        }
    }
}
