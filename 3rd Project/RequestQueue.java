package lifelink;

/** Linked FIFO queue of pending requests. */
public class RequestQueue {
    private QueueNode front;
    private QueueNode rear;

    public void enqueue(Request request) {
        QueueNode node = new QueueNode(request);
        if (rear == null) front = rear = node;
        else {
            rear.next = node;
            rear = node;
        }
    }

    public Request peek() {
        return front == null ? null : front.request;
    }

    public Request dequeue() {
        if (front == null) return null;
        Request result = front.request;
        front = front.next;
        if (front == null) rear = null;
        return result;
    }

    public boolean isEmpty() { return front == null; }
}
