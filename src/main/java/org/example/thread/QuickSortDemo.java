package org.example.thread;

public class QuickSortDemo {
    public static void main(String[] args) {
        // Example array
        int[] arr = {64, 34, 25, 12, 22, 11, 90};
        
        System.out.println("Original array:");
        printArray(arr);
        
        System.out.println("\nStarting multithreaded QuickSort...");
        
        // Use the existing QuickSortMultiThreading class
        java.util.concurrent.ForkJoinPool pool = java.util.concurrent.ForkJoinPool.commonPool();
        pool.invoke(new QuickSortMultiThreading(0, arr.length - 1, arr));
        
        System.out.println("\nSorted array:");
        printArray(arr);
        
        System.out.println("\nHow it worked:");
        System.out.println("1. Split array into smaller parts");
        System.out.println("2. Multiple threads sorted different parts simultaneously");
        System.out.println("3. Results combined automatically");
    }
    
    private static void printArray(int[] arr) {
        for (int value : arr) {
            System.out.print(value + " ");
        }
        System.out.println();
    }
}