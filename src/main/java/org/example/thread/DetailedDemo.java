package org.example.thread;

public class DetailedDemo {
    public static void main(String[] args) {
        // Larger example to see more threading
        int[] arr = {50, 30, 80, 10, 70, 20, 90, 40, 60};
        
        System.out.println("=== MULTITHREADED QUICKSORT EXAMPLE ===");
        System.out.println("Original: [50, 30, 80, 10, 70, 20, 90, 40, 60]");
        System.out.println();
        
        System.out.println("Step-by-step execution:");
        System.out.println("1. Main thread partitions around pivot");
        System.out.println("2. Creates LEFT and RIGHT tasks");
        System.out.println("3. LEFT task runs on new thread (fork)");
        System.out.println("4. RIGHT task runs on current thread (compute)");
        System.out.println("5. Both threads work simultaneously!");
        System.out.println("6. Main thread waits for left thread (join)");
        System.out.println();
        
        // Sort the array
        java.util.concurrent.ForkJoinPool pool = java.util.concurrent.ForkJoinPool.commonPool();
        pool.invoke(new QuickSortMultiThreading(0, arr.length - 1, arr));
        
        System.out.println("Final result: ");
        for (int value : arr) {
            System.out.print(value + " ");
        }
        System.out.println();
        System.out.println();
        
        System.out.println("=== WHY MULTITHREADING HELPS ===");
        System.out.println("• Single-threaded: Sorts left, THEN right (sequential)");
        System.out.println("• Multi-threaded: Sorts left AND right (parallel)");
        System.out.println("• Result: ~2x faster on multi-core systems!");
    }
}