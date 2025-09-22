package com.socialmedia;

import java.util.*;

public class Solution {
    private final Map<String, Post> posts;
    private final Map<String, String> groups;
    private final Map<String, List<String>> groupsMembers;
    private final Map<String, LinkedList<String>> groupsPosts;

    public Solution() {
        posts = new HashMap<>();
        groupsPosts = new HashMap<>();
        groups = new HashMap<>();
        groupsMembers = new HashMap<>();
    }

    public boolean createPost(String postId, String content) {
        if (posts.containsKey(postId)) return false;
        posts.put(postId, new Post(content));
        return true;
    }

    public boolean deletePost(String postId) {
        if (!posts.containsKey(postId)) return false;
        posts.remove(postId);
        return true;
    }

    public boolean reactToPost(String userId, String postId, String reactionType) {
        Post post = posts.get(postId);
        if (post == null) return false;
        return post.addReaction(userId, reactionType);
    }

    public Map<String, Integer> getReactionSummary(String postId) {
        Post post = posts.get(postId);
        return post == null ? null : post.getReactionSummary();
    }

    public boolean createGroup(String groupId, String operatorId) {
        if (groups.containsKey(groupId)) {
            return false;
        } else {
            groups.put(groupId, operatorId);
            return true;
        }
    }

    public boolean addMember(String groupId, String userId, String operatorId) {
        if (!groups.containsKey(groupId) || !groups.get(groupId).equals(operatorId) || groupsMembers.getOrDefault(groupId, List.of()).contains(userId)) {
            return false;
        } else {
            groupsMembers.compute(groupId, (key, value) -> {
                if (value == null || value.isEmpty()) {
                    value = new ArrayList<>();
                }
                value.add(userId);
                return value;

            });
            return true;
        }
    }

    public boolean sharePostToGroup(String postId, String groupId, String userId) {
        if (!groups.containsKey(groupId) || !posts.containsKey(postId)) {
            return false;
        } else {
            groupsPosts.compute(groupId, (key, value) -> {
                if (value == null || value.isEmpty()) {
                    LinkedList<String> posts = new LinkedList();
                    posts.add(postId);
                    return posts;
                }
                else {
                    value.add(postId);
                    return value;
                }

            });
            return true;
        }
    }

    public List<String> getGroupPosts(String groupId) {
        return groupsPosts.getOrDefault(groupId, new LinkedList<>());
    }

    private static class Post {
        private final String content;
        private final Map<String, String> reactions;

        public Post(String content) {
            this.content = content;
            this.reactions = new HashMap<>();
        }

        public boolean addReaction(String userId, String reactionType) {
            if (reactions.containsKey(userId)) return false;
            reactions.put(userId, reactionType);
            return true;
        }

        public Map<String, Integer> getReactionSummary() {
            Map<String, Integer> summary = new HashMap<>();
            for (String reaction : reactions.values()) {
                summary.put(reaction, summary.getOrDefault(reaction, 0) + 1);
            }
            return summary;
        }
    }
}
