package com.gym;

import java.util.*;
import java.util.stream.Collectors;

public class Solution {
    private Map<String, Map<String, Integer>> users = new HashMap<>();
    private Map<String, TreeMap<Long, Activity>> usersFutureActivity = new HashMap<>();

    private class Activity {
        String name;
        int distance;

        public Activity(String name, Integer distance) {
            this.name = name;
            this.distance = distance;
        }
    }

    public boolean addActivity(String userId, String activityType, int distance) {
        if (!users.containsKey(userId)) {
            users.put(userId, new HashMap<>());
        }
        if (distance < 0 || users.get(userId).containsKey(activityType)) {
            return false;
        }
        if (usersFutureActivity.containsKey(userId)) {
            distance += usersFutureActivity.get(userId).entrySet().stream().filter(entry -> entry.getValue().name.equals(activityType)).mapToInt(entry -> entry.getValue().distance).sum();
        }
        users.get(userId).put(activityType, distance);
        return true;
    }

    public boolean updateActivity(String userId, String activityType, int distance) {
        if (users.containsKey(userId) && users.get(userId).containsKey(activityType)) {
            users.get(userId).merge(activityType, distance, Integer::sum);
            return true;
        }
        return false;
    }

    public boolean scheduleEvent(long timestamp, String userId, String activityType, int distance, long eventTime) {
        if (timestamp >= eventTime) {
            return false;
        }
        if (usersFutureActivity.containsKey(userId)) {
            usersFutureActivity.get(userId).compute(eventTime, (key, value) -> {
                if (value == null) {
                    return new Activity(activityType, distance);
                } else {
                    value.distance += distance;
                    return value;
                }
            });
        } else {
            TreeMap<Long, Activity> activity = new TreeMap<>();
            activity.put(eventTime, new Activity(activityType, distance));
            usersFutureActivity.put(userId, activity);
        }
        return true;
    }

    public List<Map<String, Object>> getAgenda(String userId, long fromTime, long toTime) {
        if (!usersFutureActivity.containsKey(userId)) {
            return List.of();
        }

        return usersFutureActivity.get(userId).entrySet().stream().filter(entry -> fromTime <= entry.getKey() && toTime >= entry.getKey()).map(entry -> {
            Map<String, Object> event = new HashMap<>();
            event.put("activityType", entry.getValue().name);
            event.put("distance", entry.getValue().distance);
            event.put("eventTime", entry.getKey());
            return event;
        }).collect(Collectors.toList());

    }

    public Integer getActivity(String userId, String activityType) {
        return users.getOrDefault(userId, Collections.emptyMap()).get(activityType);
    }

    public Map<String, Integer> activitySummary(String userId) {
        return users.get(userId);
    }
}
