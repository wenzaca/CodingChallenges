package org.example.thread;

import java.util.concurrent.Semaphore;

public class CounterWithProduceAndConsumer {

    private final Object lock = new Object();
    private Semaphore s = new Semaphore(0);
    private Integer counter = 0;
    private Boolean finish = false;

    private void produce() throws InterruptedException {
        Thread.sleep(100);
        for (int i = 1; i <= 10; i++) {
            synchronized (lock) {
                counter++;
                lock.notify(); // Wake up consumer
                if (counter == 10) {
                    finish=true;
                }
                    else { lock.wait();
                }

            }
        }
    }

    private void consume() throws InterruptedException {
        while(!finish){
            synchronized (lock) {
                lock.wait(); // Wait for producer
                System.out.println("Counter: " + counter);
                lock.notify(); // Wake up producer
            }
        }
    }

    public void run() {
        Thread producer = new Thread(() -> {
            try {
                produce();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }, "Producer");
        Thread consumer = new Thread(() -> {
            try {
                consume();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }, "Consumer");
        producer.start();
        consumer.start();

        try {
            producer.join();  // Wait for producer to finish
            consumer.join();  // Wait for consumer to finish
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
