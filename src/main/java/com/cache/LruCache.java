package com.cache;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

class LRUCache {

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

    private Map<Integer, Node> cache;
    private LinkedList<Node> cacheData;
    private int capacity;

    public LRUCache(int capacity) {
        cacheData = new LinkedList();
        cache = new HashMap<>();
        this.capacity = capacity;
    }

    public synchronized int get(int key) {
        return cache.getOrDefault(key, new Node(-1, -1)).key;
    }

    public synchronized void put(int key, int value) {
        Node n = new Node(key, value);
        if (cacheData.contains(key)) {
            cache.remove(key);
        } else if(cacheData.size() >= capacity) {
            cacheData.removeLast();
        }
        cache.put(key, n);
        cacheData.push(n);
    }

    public static void main(String[] args) {

    }
    
    public void test() {

    }
}

