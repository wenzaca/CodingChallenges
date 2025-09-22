package org.example.thread;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class EcommerceMultiThread {

    private Map<String, Integer> products = new HashMap<>(Map.of("Shoe", 2));

    public void run(String[] args) {
        CompletableFuture<Boolean> orderFuture = new CompletableFuture<>();
        CompletableFuture<Void> paymentFuture = new CompletableFuture<>();
        CompletableFuture<Void> inventoryFuture = new CompletableFuture<>();
        CompletableFuture<Void> emailFuture = new CompletableFuture<>();
        orderFuture.completeAsync(() -> runOrderFuture("Shoe"));
        paymentFuture.completeAsync(() -> runPaymentFuture());
        inventoryFuture.completeAsync(() -> runUpdateInventoryFuture("Shoe"));
        emailFuture.completeAsync(() -> runConfirmationFuture());
        emailFuture.allOf(orderFuture, paymentFuture, inventoryFuture).join();
        System.out.println("Completed");
    }

    private Boolean runOrderFuture(String productName) {
        System.out.println("Validating product");
        return products.containsKey(productName) && products.get(productName) > 0;
    }

    private static Void runPaymentFuture() {
        System.out.println("Validating payment");
        return null;
    }

    private Void runUpdateInventoryFuture(String productName) {
        products.computeIfPresent(productName, (k, v) -> v - 1);
        System.out.println("Quantity update, now we have only " + products.get(productName) + " products");
        return null;
    }

    private static Void runConfirmationFuture() {
        System.out.println("email sent");
        return null;
    }
}