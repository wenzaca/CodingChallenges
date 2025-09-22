import java.util.*;

public class Solution {
    private Map<String, Boolean> tasks;
    private Map<String, Map<String, Object>> taskAttributes;
    private Map<String, Set<String>> dependenciesTasks;
    private Map<String, Set<String>> dependentTasks;

    public Solution() {
        tasks = new HashMap<>();
        taskAttributes = new HashMap<>();
        dependenciesTasks = new HashMap<>();
        dependentTasks = new HashMap<>();
    }

    public boolean addTask(String taskId, String title, String description, String status, int priority) {
        if (tasks.containsKey(taskId)) {
            return false;
        }
        tasks.put(taskId, true);
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("title", title);
        attributes.put("description", description);
        attributes.put("status", status);
        attributes.put("priority", priority);
        taskAttributes.put(taskId, attributes);
        return true;
    }

    public boolean updateTask(String taskId, String title, String description, String status, Integer priority) {
        if (!tasks.containsKey(taskId)) {
            return false;
        }
        Map<String, Object> attributes = taskAttributes.get(taskId);
        if (title != null) {
            attributes.put("title", title);
        }
        if (description != null) {
            attributes.put("description", description);
        }
        if (status != null) {
            attributes.put("status", status);
            if ("Closed".equals(status)) {
                dependentTasks.getOrDefault(taskId, Collections.emptySet()).forEach(dependentTaskId -> {
                    boolean allDependenciesClosed = dependenciesTasks.getOrDefault(dependentTaskId, Collections.emptySet())
                        .stream().allMatch(depId -> "Closed".equals(taskAttributes.get(depId).get("status")));
                    if (allDependenciesClosed) {
                        taskAttributes.get(dependentTaskId).put("status", "Open");
                    }
                });
            }
        }
        if (priority != null) {
            attributes.put("priority", priority);
        }
        return true;
    }

    public boolean removeTask(String taskId) {
        if (tasks.containsKey(taskId)) {
            tasks.remove(taskId);
            taskAttributes.remove(taskId);
            dependentTasks.getOrDefault(taskId, Collections.emptySet()).forEach(
                    dependentTaskId -> {
                        dependenciesTasks.get(dependentTaskId).remove(taskId);
                    }
            );
            dependenciesTasks.getOrDefault(taskId, Collections.emptySet()).forEach(
                    dependencyTaskId -> {
                        dependentTasks.get(dependencyTaskId).remove(taskId);
                    }
            );
            dependenciesTasks.remove(taskId);
            dependentTasks.remove(taskId);
            return true;
        }
        return false;
    }

    public List<String> getTasksByStatus(String status) {
        List<String> taskIds = new ArrayList<>();
        for (Map.Entry<String, Map<String, Object>> entry : taskAttributes.entrySet()) {
            if (status.equals(entry.getValue().get("status"))) {
                taskIds.add(entry.getKey());
            }
        }
        Collections.sort(taskIds);
        return taskIds;
    }

    public List<String> getTasksByPriority(int priority) {
        List<String> taskIds = new ArrayList<>();
        for (Map.Entry<String, Map<String, Object>> entry : taskAttributes.entrySet()) {
            if (priority == (int) entry.getValue().get("priority")) {
                taskIds.add(entry.getKey());
            }
        }
        Collections.sort(taskIds);
        return taskIds;
    }

    public boolean addDependency(String taskId, String dependencyTaskId) {
        if (!tasks.containsKey(taskId) || !taskAttributes.containsKey(taskId) ||
                    !tasks.containsKey(dependencyTaskId) || !taskAttributes.containsKey(dependencyTaskId) ||
                    dependenciesTasks.getOrDefault(dependencyTaskId, Collections.emptySet()).contains(taskId) ||
                    dependenciesTasks.getOrDefault(taskId, Collections.emptySet()).contains(dependencyTaskId)) {
            return false;
        }
        else {
            dependenciesTasks.computeIfAbsent(taskId, k -> new HashSet<>()).add(dependencyTaskId);
            dependentTasks.computeIfAbsent(dependencyTaskId, k -> new HashSet<>()).add(taskId);
        }
        return true;
    }

    public boolean removeDependency(String taskId, String dependencyTaskId) {
        if (!tasks.containsKey(taskId) || !taskAttributes.containsKey(taskId) ||
                    !tasks.containsKey(dependencyTaskId) || !taskAttributes.containsKey(dependencyTaskId) ||
                    !dependenciesTasks.getOrDefault(taskId, Collections.emptySet()).contains(dependencyTaskId)) {
            return false;
        }

        dependenciesTasks.get(taskId).remove(dependencyTaskId);
        dependentTasks.get(dependencyTaskId).remove(taskId);
        return true;
    }

    public List<String> getDependentTasks(String taskId) {
        return new ArrayList<>(dependentTasks.getOrDefault(taskId, Set.of()));

    }
}
