package com.atomic;

import java.util.LinkedList;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicReference;

public class TestAtomicReference {

    public static void main(String[] args) {
        TestModel test = new TestModel("");
        Thread t1 = new Thread(() -> test.setName("T1"), "T1");
        Thread t2 = new Thread(() -> test.setName("T2"), "T2");
        Thread t3 = new Thread(() -> test.setName("T3"), "T3");

        new LinkedList<String>();

        t3.start();
        t1.start();
        t2.start();

        System.out.println(test.getName());

        AtomicReference<TestModel> atomicReference = new AtomicReference<>(test);
        t1.run();
        System.out.println(test.getName());
        t2.run();
        System.out.println(test.getName());
        t3.run();
        System.out.println(test.getName());
    }
}
