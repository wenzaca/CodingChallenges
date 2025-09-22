import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

class ConcurrentLRUCache {

    private class Node {
        int key;
        int value;
        Node prev, next;

        public Node(int key, int value) {
            this.key = key;
            this.value = value;
        }
    }

    private final ConcurrentHashMap<Integer, Node> cache;
    private final Node head, tail;
    private final int capacity;
    private volatile int size = 0;
    private final ReentrantLock lock = new ReentrantLock();

    public ConcurrentLRUCache(int capacity) {
        this.capacity = capacity;
        cache = new ConcurrentHashMap<>();
        head = new Node(0, 0);
        tail = new Node(0, 0);
        head.next = tail;
        tail.prev = head;
    }

    public int get(int key) {
        Node node = cache.get(key);
        if (node == null) return -1;
        
        lock.lock();
        try {
            moveToHead(node);
            return node.value;
        } finally {
            lock.unlock();
        }
    }

    public void put(int key, int value) {
        Node existing = cache.get(key);
        
        lock.lock();
        try {
            if (existing != null) {
                existing.value = value;
                moveToHead(existing);
            } else {
                Node newNode = new Node(key, value);
                cache.put(key, newNode);
                addNode(newNode);
                size++;
                
                if (size > capacity) {
                    Node tail = popTail();
                    cache.remove(tail.key);
                    size--;
                }
            }
        } finally {
            lock.unlock();
        }
    }

    private void addNode(Node node) {
        node.prev = head;
        node.next = head.next;
        head.next.prev = node;
        head.next = node;
    }

    private void removeNode(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void moveToHead(Node node) {
        removeNode(node);
        addNode(node);
    }

    private Node popTail() {
        Node lastNode = tail.prev;
        removeNode(lastNode);
        return lastNode;
    }
}