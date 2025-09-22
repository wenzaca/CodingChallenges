package com.book;

import java.util.*;

import java.util.*;

public class Solution {

    private final Map<String, String> books = new HashMap<>();
    private final Map<String, Boolean> borrowStatus = new HashMap<>();
    private final Map<String, List<String>> borrowHistory = new HashMap<>();
    private final Map<String, Queue<String>> reservations = new HashMap<>();

    public boolean addBook(String bookId, String title){
        if (!books.containsKey(bookId)) {
            books.put(bookId, title);
            borrowStatus.put(bookId, false);
            return true;
        }
        return false;
    }

    public String checkAvailability(String bookId) {
        if (books.containsKey(bookId) && !borrowStatus.get(bookId)) {
            return books.get(bookId);
        }
        return null;
    }

    public boolean borrowBook(String userId, String bookId) {
        if (books.containsKey(bookId) && !borrowStatus.get(bookId)) {
            borrowStatus.put(bookId, true);
            updateBorrowHistory(userId, bookId);
            return true;
        }
        return false;
    }

    public boolean returnBook(String bookId) {
        if (borrowStatus.containsKey(bookId) && borrowStatus.get(bookId)) {
            if (reservations.containsKey(bookId) && !reservations.get(bookId).isEmpty()) {
                updateBorrowHistory(reservations.get(bookId).poll(), bookId);
            } else {
                borrowStatus.put(bookId, false);
            }
            return true;
        }
        return false;
    }

    public List<String> getBorrowHistory(String bookId) {
        return borrowHistory.getOrDefault(bookId, new ArrayList<>());
    }

    private void updateBorrowHistory(String userId, String bookId) {
        if (!borrowHistory.containsKey(bookId)) {
            borrowHistory.put(bookId, new ArrayList<>());
        }
        borrowHistory.get(bookId).add(userId);
    }

    public boolean reserveBook(String userId, String bookId) {
        if (!books.containsKey(bookId) || !borrowStatus.getOrDefault(bookId, true)) {
            return false;
        }

        if(reservations.containsKey(bookId) && reservations.get(bookId).contains(userId)) {
            return false;
        }

        reservations.compute(bookId, (key, value) -> {
            if (value == null) {
                value = new LinkedList<String>();
            }
            value.add(userId);
            return value;
        });
        return true;
    }

    public String notifyAvailability(String bookId) {
        if (!books.containsKey(bookId) || !reservations.containsKey(bookId) || reservations.get(bookId).isEmpty()) {
            return null;
        }

        return reservations.get(bookId).peek();
    }

    public String checkReservation(String bookId) {
        if (!books.containsKey(bookId) || !reservations.containsKey(bookId)) {
            return null;
        }

        return reservations.get(bookId).peek();
    }
}
