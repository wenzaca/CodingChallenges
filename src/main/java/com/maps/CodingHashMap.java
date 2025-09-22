package com.maps;

import java.util.HashMap;
import java.util.Map;

public class CodingHashMap {

    Map map = new HashMap<String, String>();

    public static void main(String[] args) {
        new CodingHashMap();
    }

    public void test() {
        map.computeIfAbsent("test", key -> {
            System.out.println(key);
            return "value";
        });

    }
}
