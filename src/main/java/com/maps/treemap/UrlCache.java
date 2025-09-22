package com.maps.treemap;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class UrlCache {

    TreeMap<String, String> cache = new TreeMap<>();
    Set<String> testKeys = new HashSet();

    public static void main(String[] args) throws InterruptedException {
        new UrlCache().test();
    }

    public void test() throws InterruptedException {
        this.retrieve("test");
        this.retrieve("test");
        this.retrieve("test");
        this.retrieve("test");
        Thread.sleep(5000);
        Thread t1 = new Thread(() ->
        this.retrieve("test"));
        Thread t2 = new Thread(() ->
                                       this.retrieve("test"));
        Thread t3 = new Thread(() ->
                                       this.retrieve("test"));
        Thread t4 = new Thread(() ->
                                       this.retrieve("test"));
        this.retrieve("test");
        this.retrieve("test");
        this.retrieve("test");
        this.retrieve("test2");
        this.retrieve("test2");
        this.retrieve("test2");

        t2.start();
        t3.start();
        t4.start();
        t1.start();
        t1.join();
        t2.join();
        t3.join();
        t4.join();
        assertOldestKeysDeleted();
    }

    public synchronized String fetchAndCache(String url) {
        Stream<String> urlCached = cache.keySet().stream().filter(name -> name.startsWith(url));
        if (urlCached.count() > 2) {
            cache.remove(cache.keySet().stream().toList().get(2));
        }
        String key = url + "_" + String.valueOf(Instant.now().toEpochMilli());
        testKeys.add(key);
        cache.put(key, url + "Content");
        return url + "Content";
    }

    public String retrieve(String url) {
        long now = Instant.now().toEpochMilli();
        return cache.keySet().stream().filter(name -> name.startsWith(url)).filter(key ->
            now < Long.valueOf(key.split("_")[1]) + Instant.now().minus(5, ChronoUnit.SECONDS).toEpochMilli()
        ).findFirst().orElse(fetchAndCache(url));

    }

    public void assertOldestKeysDeleted() {
        Map<String, List<Long>> keysByPrefix = testKeys.stream()
                                                           .collect(Collectors.groupingBy(
                                                                   key -> key.split("_")[0],
                                                                   Collectors.mapping(
                                                                           key -> Long.valueOf(key.split("_")[1]),
                                                                           Collectors.toList()
                                                                   )
                                                           ));

        keysByPrefix.forEach((prefix, timestamps) -> {
            if (timestamps.size() > 3) {
                Collections.sort(timestamps);
                List<Long> oldestDeleted = timestamps.subList(0, timestamps.size() - 3);

                cache.keySet().stream()
                           .filter(key -> key.startsWith(prefix))
                           .forEach(key -> {
                               long timestamp = Long.valueOf(key.split("_")[1]);
                               assert !oldestDeleted.contains(timestamp) :
                                       "Oldest key " + key + " should have been deleted";
                           });
            }
        });
    }
}
