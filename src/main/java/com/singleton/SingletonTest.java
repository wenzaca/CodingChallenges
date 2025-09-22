package com.singleton;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class SingletonTest {

    public static void main(String[] args) {
        SingletonTest model = new SingletonTest();
        model.testSingleton();
    }

    private void testSingleton() {
        ExecutorService executorService = Executors.newFixedThreadPool(3);
        Callable<SingletonModel> callable = new Callable<>() {
            @Override
            public SingletonModel call() {
                return new SingletonModel().getInstace();
            }
        };
        Future<SingletonModel> submit = executorService.submit(callable);
        Future<SingletonModel> submit2 = executorService.submit(callable);
        Future<SingletonModel> submit3 = executorService.submit(callable);
        try {
            Thread.sleep(100);
            while (!submit.isDone() || !submit2.isDone() || !submit3.isDone()){}
            assert submit.get().equals(submit2.get());
            assert submit.get().equals(submit3.get());
            assert submit2.get().equals(submit3.get());
            assert submit2.get().equals(submit2.get());
            executorService.shutdown();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }


    }
}
