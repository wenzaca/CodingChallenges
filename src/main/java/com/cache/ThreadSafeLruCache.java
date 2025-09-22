import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.concurrent.locks.ReentrantReadWriteLock;

class ThreadSafeLRUCache {

    private class Node {
        int key;
        int value;

        public Node(int key, int value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            Node newN = (Node) o;
            return this.key == newN.key;
        }
    }

    private final Map<Integer, Node> cache;
    private final LinkedList<Node> cacheData;
    private final int capacity;
    private int currCapacity = 0;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public ThreadSafeLRUCache(int capacity) {
        cacheData = new LinkedList<>();
        cache = new HashMap<>();
        this.capacity = capacity;
    }

    public int get(int key) {
        lock.readLock().lock();
        try {
            if (cache.containsKey(key)) {
                Node n = cache.get(key);
                if (cacheData.contains(n)) {
                    // Need write lock for modification
                    lock.readLock().unlock();
                    lock.writeLock().lock();
                    try {
                        cacheData.remove(n);
                        cacheData.push(n);
                        return n.value;
                    } finally {
                        lock.writeLock().unlock();
                        lock.readLock().lock();
                    }
                } else {
                    return -1;
                }
            } else {
                return -1;
            }
        } finally {
            lock.readLock().unlock();
        }
    }

    public void put(int key, int value) {
        lock.writeLock().lock();
        try {
            Node n = new Node(key, value);
            if (cache.containsKey(key)) {
                cache.remove(key);
                cacheData.remove(n);
                currCapacity--;
            } else if(currCapacity >= capacity) {
                Node node = cacheData.removeLast();
                cache.remove(node.key);
            }
            currCapacity++;
            cache.put(key, n);
            cacheData.push(n);
        } finally {
            lock.writeLock().unlock();
        }
    }
}