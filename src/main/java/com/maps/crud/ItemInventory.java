package com.maps.crud;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import javax.management.InstanceNotFoundException;

public class ItemInventory {
    private Map<String, Integer> inventory = new HashMap<>();
    private Map<User, Map<String, Integer>> userInventory = new HashMap<>();

    public static void main(String[] args) {
        new ItemInventory();
    }

    public boolean addItem(String name, Integer quantity) {
        inventory.compute(name, (key, value) -> inventory.getOrDefault(key, 0) + quantity);
        return true;
    }

    public boolean addUser(String name, Integer quantity) {
        User user = new User(name, quantity);
        if (userInventory.containsKey(user)) {
            return false;
        }
        userInventory.computeIfAbsent(user, (key) -> new HashMap<>());
        return true;
    }

    public Integer getItem(String name) {
        if (inventory.containsKey(name)) {
            return inventory.getOrDefault(name, 0);
        } else {
            throw new RuntimeException("Item " + name + "is not in inventory");
        }
    }

    public Map<String, Integer> getUser(String name) {
        if (userInventory.containsKey(name)) {
            return userInventory.get(new User(name, 0));
        } else {
            throw new RuntimeException("User " + name + "is not found");
        }
    }

    public Map<String, Integer> searchItem(String namePrefix, String nameSuffix) {
        LinkedHashMap<String, Integer> foundItems = inventory.entrySet().stream().filter((entrySet) -> entrySet.getKey().startsWith(namePrefix) &&
                                                                                                            entrySet.getKey().endsWith(nameSuffix))
                                                          .sorted(Map.Entry.<String, Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey()))
                                                          .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
        if (foundItems.isEmpty()) {
            throw new RuntimeException("No items with prefix " + namePrefix + " and suffix " +nameSuffix + " found");
        } else return foundItems;
    }

    public boolean removeItem(String name, Integer quantity) {
        Integer quantityInStock = this.getItem(name);
        if (quantityInStock == 0 || quantityInStock < quantity) {
            return false;
        } else {
            inventory.computeIfPresent(name, (key, value) -> inventory.get(key) - quantityInStock);
            return true;
        }
    }

    public boolean moveItemToUser(String userName, String itemName, Integer quantity) {
        if (!this.inventory.containsKey(itemName)) {
            return false;
        } if (!this.userInventory.containsKey(userName)) {
            return false;
        } return false;


    }
}
