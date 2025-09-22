package org.example.thread;

public class EvenOdd {
    public static void main(String[] args) {
        Runnable runnableEven = new Runnable() {
            private int counter = 2;

            @Override
            public void run() {
                System.out.println(counter);
                counter+=2;
            }
        };

        Runnable runnableOdd = new Runnable() {
            private int counter = 1;

            @Override
            public void run() {
                System.out.println(counter);
                counter+=2;
            }
        };
        Thread threadEven = new Thread(runnableEven, "Even");
        Thread threadOdd = new Thread(runnableOdd, "Even");
        for (int i = 0; i < 10; i++) {
            threadOdd.run();
            threadEven.run();
        }
    }


}