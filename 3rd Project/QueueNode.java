package lifelink;

public class QueueNode {
    Request request;
    QueueNode next;

    public QueueNode(Request request) {
        this.request = request;
    }
}
