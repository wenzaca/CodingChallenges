package com.maps.chat;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

public class ChatMessagesSystemAI {

    // Message class to store message data with expiration info
    private static class Message {
        private String content;
        private long timestamp;
        private long expiryTime; // timestamp + expiry, or Long.MAX_VALUE if no expiry
        private boolean deleted;

        public Message(String content, long timestamp, long expiry) {
            this.content = content;
            this.timestamp = timestamp;
            this.expiryTime = (expiry > 0) ? timestamp + expiry : Long.MAX_VALUE;
            this.deleted = false;
        }

        public Message(String content, long timestamp) {
            this(content, timestamp, 0);
        }

        public boolean isExpired(long currentTime) {
            return currentTime >= expiryTime;
        }

        public boolean isValid(long currentTime) {
            return !deleted && !isExpired(currentTime);
        }

        public String getContent() { return content; }
        public long getTimestamp() { return timestamp; }
        public long getExpiryTime() { return expiryTime; }
        public void setDeleted(boolean deleted) { this.deleted = deleted; }
        public boolean isDeleted() { return deleted; }
    }

    // User messages storage: userId -> (messageId -> Message)
    private Map<String, Map<String, Message>> userMessages;

    // Backup storage: timestamp -> Map<userId, Map<messageId, Message>>
    private TreeMap<Long, Map<String, Map<String, Message>>> backups;

    public ChatMessagesSystemAI() {
        this.userMessages = new HashMap<>();
        this.backups = new TreeMap<>();
    }

    // Level 1: Basic Chat Message Storage
    public String sendMessage(String userId, String messageId, String message) {
        userMessages.computeIfAbsent(userId, k -> new HashMap<>())
                    .put(messageId, new Message(message, 0));
        return "";
    }

    public String getMessage(String userId, String messageId) {
        Map<String, Message> messages = userMessages.get(userId);
        if (messages == null) return "";

        Message msg = messages.get(messageId);
        return (msg != null && msg.isValid(Instant.now().getEpochSecond())) ? msg.getContent() : "";
    }

    public String deleteMessage(String userId, String messageId) {
        Map<String, Message> messages = userMessages.get(userId);
        if (messages == null) return "false";

        Message msg = messages.get(messageId);
        if (msg == null || msg.isDeleted()) return "false";

        msg.setDeleted(true);
        return "true";
    }

    // Level 2: Message Filtering
    public String listMessages(String userId) {
        return listMessagesAt(userId, String.valueOf(Long.MAX_VALUE));
    }

    public String listMessagesByPrefix(String userId, String prefix) {
        return listMessagesByPrefixAt(userId, prefix, String.valueOf(Long.MAX_VALUE));
    }

    // Level 3: Expiring Messages

    public String sendMessageAt(String userId, String messageId, String message, String timestamp) {
        long ts = Long.parseLong(timestamp);
        userMessages.computeIfAbsent(userId, k -> new HashMap<>())
                    .put(messageId, new Message(message, ts));
        return "";
    }

    public String sendMessageWithExpiry(String userId, String messageId, String message,
                                        String timestamp, String expiry) {
        long ts = Long.parseLong(timestamp);
        long exp = Long.parseLong(expiry);
        userMessages.computeIfAbsent(userId, k -> new HashMap<>())
                    .put(messageId, new Message(message, ts, exp));
        return "";
    }

    public String deleteMessageAt(String userId, String messageId, String timestamp) {
        long ts = Long.parseLong(timestamp);
        Map<String, Message> messages = userMessages.get(userId);
        if (messages == null) return "false";

        Message msg = messages.get(messageId);
        if (msg == null || msg.isDeleted() || msg.isExpired(ts)) return "false";

        msg.setDeleted(true);
        return "true";
    }

    public String getMessageAt(String userId, String messageId, String timestamp) {
        long ts = Long.parseLong(timestamp);
        Map<String, Message> messages = userMessages.get(userId);
        if (messages == null) return "";

        Message msg = messages.get(messageId);
        return (msg != null && msg.isValid(ts)) ? msg.getContent() : "";
    }

    public String listMessagesAt(String userId, String timestamp) {
        long ts = Long.parseLong(timestamp);
        Map<String, Message> messages = userMessages.get(userId);
        if (messages == null) return "";

        List<String> validMessages = messages.entrySet().stream()
                                             .filter(entry -> entry.getValue().isValid(ts))
                                             .sorted(Map.Entry.comparingByKey())
                                             .map(entry -> entry.getKey() + "(" + entry.getValue().getContent() + ")")
                                             .collect(Collectors.toList());

        return String.join(", ", validMessages);
    }

    public String listMessagesByPrefixAt(String userId, String prefix, String timestamp) {
        long ts = Long.parseLong(timestamp);
        Map<String, Message> messages = userMessages.get(userId);
        if (messages == null) return "";

        List<String> validMessages = messages.entrySet().stream()
                                             .filter(entry -> entry.getKey().startsWith(prefix))
                                             .filter(entry -> entry.getValue().isValid(ts))
                                             .sorted(Map.Entry.comparingByKey())
                                             .map(entry -> entry.getKey() + "(" + entry.getValue().getContent() + ")")
                                             .collect(Collectors.toList());

        return String.join(", ", validMessages);
    }

    // Level 4: Message Backup and Restoration

    public String zipMessages(String timestamp) {
        long ts = Long.parseLong(timestamp);

        // Create deep copy of current state, filtering out expired/deleted messages
        Map<String, Map<String, Message>> backup = new HashMap<>();
        int activeMessageCount = 0;

        for (Map.Entry<String, Map<String, Message>> userEntry : userMessages.entrySet()) {
            String userId = userEntry.getKey();
            Map<String, Message> userMsgs = userEntry.getValue();

            Map<String, Message> validUserMsgs = new HashMap<>();
            for (Map.Entry<String, Message> msgEntry : userMsgs.entrySet()) {
                String messageId = msgEntry.getKey();
                Message msg = msgEntry.getValue();

                if (msg.isValid(ts)) {
                    // Create a copy of the message
                    Message msgCopy = new Message(msg.getContent(), msg.getTimestamp(),
                                                  msg.getExpiryTime() - msg.getTimestamp());
                    validUserMsgs.put(messageId, msgCopy);
                    activeMessageCount++;
                }
            }

            if (!validUserMsgs.isEmpty()) {
                backup.put(userId, validUserMsgs);
            }
        }

        backups.put(ts, backup);
        return String.valueOf(activeMessageCount);
    }

    public String unzipMessages(String restoreTimestamp, String backupTimestamp) {
        long restoreTs = Long.parseLong(restoreTimestamp);
        long backupTs = Long.parseLong(backupTimestamp);

        // Find the latest backup at or before backupTimestamp
        Map.Entry<Long, Map<String, Map<String, Message>>> backupEntry =
                backups.floorEntry(backupTs);

        if (backupEntry == null) {
            return ""; // No backup found
        }

        Map<String, Map<String, Message>> backup = backupEntry.getValue();

        // Clear current messages and restore from backup
        userMessages.clear();

        // Deep copy and recalculate expiration times
        for (Map.Entry<String, Map<String, Message>> userEntry : backup.entrySet()) {
            String userId = userEntry.getKey();
            Map<String, Message> userMsgs = userEntry.getValue();

            Map<String, Message> restoredMsgs = new HashMap<>();
            for (Map.Entry<String, Message> msgEntry : userMsgs.entrySet()) {
                String messageId = msgEntry.getKey();
                Message originalMsg = msgEntry.getValue();

                // Recalculate expiry based on restore timestamp
                long originalExpiry = originalMsg.getExpiryTime() - originalMsg.getTimestamp();
                Message restoredMsg = new Message(originalMsg.getContent(), restoreTs, originalExpiry);
                restoredMsgs.put(messageId, restoredMsg);
            }

            userMessages.put(userId, restoredMsgs);
        }

        return "";
    }

    // Helper method to process queries
    public List<String> processQueries(List<List<String>> queries) {
        List<String> results = new ArrayList<>();

        for (List<String> query : queries) {
            String operation = query.get(0);
            String result = "";

            switch (operation) {
                case "SEND_MESSAGE":
                    result = sendMessage(query.get(1), query.get(2), query.get(3));
                    break;
                case "GET_MESSAGE":
                    result = getMessage(query.get(1), query.get(2));
                    break;
                case "DELETE_MESSAGE":
                    result = deleteMessage(query.get(1), query.get(2));
                    break;
                case "LIST_MESSAGES":
                    result = listMessages(query.get(1));
                    break;
                case "LIST_MESSAGES_BY_PREFIX":
                    result = listMessagesByPrefix(query.get(1), query.get(2));
                    break;
                case "SEND_MESSAGE_AT":
                    result = sendMessageAt(query.get(1), query.get(2), query.get(3), query.get(4));
                    break;
                case "SEND_MESSAGE_WITH_EXPIRY":
                    result = sendMessageWithExpiry(query.get(1), query.get(2), query.get(3),
                                                   query.get(4), query.get(5));
                    break;
                case "DELETE_MESSAGE_AT":
                    result = deleteMessageAt(query.get(1), query.get(2), query.get(3));
                    break;
                case "GET_MESSAGE_AT":
                    result = getMessageAt(query.get(1), query.get(2), query.get(3));
                    break;
                case "LIST_MESSAGES_AT":
                    result = listMessagesAt(query.get(1), query.get(2));
                    break;
                case "LIST_MESSAGES_BY_PREFIX_AT":
                    result = listMessagesByPrefixAt(query.get(1), query.get(2), query.get(3));
                    break;
                case "ZIP_MESSAGES":
                    result = zipMessages(query.get(1));
                    break;
                case "UNZIP_MESSAGES":
                    result = unzipMessages(query.get(1), query.get(2));
                    break;
            }

            results.add(result);
        }

        return results;
    }

    // Test method to demonstrate functionality
    public static void main(String[] args) {
        ChatMessagesSystemAI system = new ChatMessagesSystemAI();

        // Test Level 1 operations
        System.out.println("=== Level 1 Test ===");
        List<List<String>> level1Queries = Arrays.asList(
                Arrays.asList("SEND_MESSAGE", "Alice", "msg1", "Hello Bob!"),
                Arrays.asList("SEND_MESSAGE", "Alice", "msg2", "How are you?"),
                Arrays.asList("GET_MESSAGE", "Alice", "msg1"),
                Arrays.asList("GET_MESSAGE", "Alice", "msg3"),
                Arrays.asList("DELETE_MESSAGE", "Alice", "msg1"),
                Arrays.asList("DELETE_MESSAGE", "Alice", "msg3")
        );

        List<String> results = system.processQueries(level1Queries);
        for (String result : results) {
            System.out.println("\"" + result + "\"");
        }

        // Reset system for Level 2 test
        system = new ChatMessagesSystemAI();
        System.out.println("\n=== Level 2 Test ===");
        List<List<String>> level2Queries = Arrays.asList(
                Arrays.asList("SEND_MESSAGE", "Alice", "msg10", "Meeting at 5"),
                Arrays.asList("SEND_MESSAGE", "Alice", "msg20", "See you soon"),
                Arrays.asList("SEND_MESSAGE", "Alice", "note1", "Buy groceries"),
                Arrays.asList("LIST_MESSAGES_BY_PREFIX", "Alice", "msg"),
                Arrays.asList("LIST_MESSAGES", "Alice"),
                Arrays.asList("LIST_MESSAGES_BY_PREFIX", "Bob", "")
        );

        results = system.processQueries(level2Queries);
        for (String result : results) {
            System.out.println("\"" + result + "\"");
        }

        // Reset system for Level 3 test
        system = new ChatMessagesSystemAI();
        System.out.println("\n=== Level 3 Test ===");
        List<List<String>> level3Queries = Arrays.asList(
                Arrays.asList("SEND_MESSAGE_WITH_EXPIRY", "Alice", "msg1", "See you soon", "11", "10"),
                Arrays.asList("SEND_MESSAGE_AT", "Alice", "msg2", "Good morning!", "4"),
                Arrays.asList("DELETE_MESSAGE_AT", "Alice", "msg1", "8"),
                Arrays.asList("GET_MESSAGE_AT", "Alice", "msg1", "12"),
                Arrays.asList("LIST_MESSAGES_AT", "Alice", "13"),
                Arrays.asList("LIST_MESSAGES_AT", "Alice", "20")
        );

        results = system.processQueries(level3Queries);
        for (String result : results) {
            System.out.println("\"" + result + "\"");
        }

        // Reset system for Level 4 test
        system = new ChatMessagesSystemAI();
        System.out.println("\n=== Level 4 Test ===");
        List<List<String>> level4Queries = Arrays.asList(
                Arrays.asList("SEND_MESSAGE_WITH_EXPIRY", "Bob", "msg1", "Meeting at 5", "60", "30"),
                Arrays.asList("ZIP_MESSAGES", "70"),
                Arrays.asList("SEND_MESSAGE_WITH_EXPIRY", "Bob", "msg2", "Dinner at 8", "75", "20"),
                Arrays.asList("UNZIP_MESSAGES", "100", "70"),
                Arrays.asList("LIST_MESSAGES_AT", "Bob", "100")
        );

        results = system.processQueries(level4Queries);
        for (String result : results) {
            System.out.println("\"" + result + "\"");
        }
    }
}
