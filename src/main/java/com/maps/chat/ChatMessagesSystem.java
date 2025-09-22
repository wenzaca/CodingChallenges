package com.maps.chat;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class ChatMessagesSystem {

    public class Message {
        String id;
        String content = "";

        public Message(String id, String content) {
            this.id = id;
            this.content = content;
        }

        public Message(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;

            Message message = (Message) o;
            return Objects.equals(id, message.id);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(id);
        }
    }

    /**
     * queries = [
     * ["SEND_MESSAGE", "Alice", "msg1", "Hello Bob!"],
     * ["SEND_MESSAGE", "Alice", "msg2", "How are you?"],
     * ["GET_MESSAGE", "Alice", "msg1"],
     * ["GET_MESSAGE", "Alice", "msg3"],
     * ["DELETE_MESSAGE", "Alice", "msg1"],
     * ["DELETE_MESSAGE", "Alice", "msg3"]
     * ]
     *
     * Output:
     * ""   # Message stored
     * ""   # Message stored
     * "Hello Bob!"
     * ""   # Message does not exist
     * "true"   # Message deleted
     * "false"  # Message does not exist
     */

    private Map<String, Set<Message>> userMessage = new HashMap<>();
    private Map<String, String> messages = new HashMap<>();

    public String sendMessage(String userId, String messageId, String message) {
        userMessage.compute(userId, (key, value) -> {
            Message message1 = new Message(messageId, message);
            if (value == null) {
                Set<Message> objects = new HashSet<>();
                objects.add(message1);
                return objects;
            } else {
                value.add(message1);
                return value;
            }
        });
        messages.put(messageId, message);
        return "";
    }

    public String getMessage(String userId, String messageId) {
        return messages.getOrDefault(messageId, "");
    }

    public String deleteMessage(String userId, String messageId) {
        if (userMessage.containsKey(userId)) {
            Message message = new Message(messageId);
            if (userMessage.get(userId).contains(message)) {
                userMessage.computeIfPresent(userId, (key, value) -> {
                    value.remove(message);
                    return value;
                });
                messages.remove(messageId);
                return "true";
            }
        }
        return "false";
    }

    public String listMessagesByPrefix(String userId, String messageIdPrefix) {
        StringBuilder sb = new StringBuilder();
        if (!userMessage.containsKey(userId)) {
            return "";
        }
        messages.entrySet().stream().filter(entry -> entry.getKey()
                                                          .startsWith(messageIdPrefix))
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> sb.append(entry.getKey() + "(" + entry.getValue() + "), "));
        sb.replace(sb.length() - 2, sb.length(), "");
        return sb.toString();
    }

    public String listUserMessages(String userId) {
        StringBuilder sb = new StringBuilder();
        userMessage.getOrDefault(userId, new HashSet<>()).stream().sorted((message, message2) -> message.id.compareTo(message2.id))
                                             .forEach(entry -> sb.append(entry.id + "(" + entry.content + "), "));
        sb.replace(sb.length() - 2, sb.length(), "");
        new AtomicInteger(0).compareAndSet(0, 1);
        return sb.toString();
    }

    /**
     * queries = [
     * ["SEND_MESSAGE", "Alice", "msg10", "Meeting at 5"],
     * ["SEND_MESSAGE", "Alice", "msg20", "See you soon"],
     * ["SEND_MESSAGE", "Alice", "note1", "Buy groceries"],
     * ["LIST_MESSAGES_BY_PREFIX", "Alice", "msg"],
     * ["LIST_MESSAGES", "Alice"],
     * ["LIST_MESSAGES_BY_PREFIX", "Bob", ""]
     * ]
     *
     * Output
     * "msg10(Meeting at 5), msg20(See you soon)"
     * "msg10(Meeting at 5), msg20(See you soon), note1(Buy groceries)"
     * ""   # Bob has no messages
     */


    public static void main(String[] args) {
        new ChatMessagesSystem().test();
    }

    public void test() {
        System.out.println(this.sendMessage("Alice", "msg1", "Hello Bob!"));
        System.out.println(this.sendMessage("Alice", "msg2", "How are you?"));
        System.out.println(this.getMessage("Alice", "msg1"));
        System.out.println(this.getMessage("Alice", "msg3"));
        System.out.println(this.deleteMessage("Alice", "msg1"));
        System.out.println(this.deleteMessage("Alice", "msg3"));

        messages = new HashMap<>();
        userMessage = new HashMap<>();

        System.out.println(this.sendMessage("Alice", "msg10", "Meeting at 5"));
        System.out.println(this.sendMessage("Alice", "msg20", "See you soon"));
        System.out.println(this.sendMessage("Alice", "note1", "Buy groceries"));
        System.out.println(this.listMessagesByPrefix("Alice", "msg"));
        System.out.println(this.listUserMessages("Alice"));
        System.out.println(this.listMessagesByPrefix("Bob", ""));

        /**
         * queries = [
         * ["SEND_MESSAGE", "Alice", "msg10", "Meeting at 5"],
         * ["SEND_MESSAGE", "Alice", "msg20", "See you soon"],
         * ["SEND_MESSAGE", "Alice", "note1", "Buy groceries"],
         * ["LIST_MESSAGES_BY_PREFIX", "Alice", "msg"],
         * ["LIST_MESSAGES", "Alice"],
         * ["LIST_MESSAGES_BY_PREFIX", "Bob", ""]
         * ]
         *
         * Output
         * "msg10(Meeting at 5), msg20(See you soon)"
         * "msg10(Meeting at 5), msg20(See you soon), note1(Buy groceries)"
         * ""   # Bob has no messages
         */
    }
}
