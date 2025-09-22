package com;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SynchronizeTest {
    private Object lock = new Object();
    private Object lock2 = new Object();

    public static void main(String[] args) throws InterruptedException {
        new SynchronizeTest().test();
    }

    private void test() throws InterruptedException {
        ExecutorService executorService = Executors.newFixedThreadPool(2);
        executorService.submit(() -> {
            try {
                execution1();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        executorService.submit(() -> {
            try {
                execution2();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private void execution1() throws InterruptedException {
        synchronized (lock2) {
            try {
                System.out.println("execution1 sleeping ");
                Thread.sleep(1000);
                System.out.println("execution1 in Lock");
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void execution2() throws InterruptedException {
        Thread.sleep(10);
        synchronized (lock) {
            try {
                System.out.println("execution2 sleeping ");
                Thread.sleep(1000);
                System.out.println("execution2 in Lock");
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
