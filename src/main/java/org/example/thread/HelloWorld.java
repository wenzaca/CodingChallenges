package org.example.thread;

public class HelloWorld {
    public static void main(String[] args) {
        Runnable helloWorldRunnable = new Runnable() {
            @Override
            public void run() {
                System.out.println("Hello World");
            }
        };
        Thread helloWorldThread = new Thread(helloWorldRunnable, "HELLO WORLD");
        helloWorldThread.run();
    }


}