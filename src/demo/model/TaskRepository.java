package demo.model;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Repository in memoria, thread-safe. In un'app reale questo sarebbe
 * il punto in cui parlare con un database.
 */
public final class TaskRepository {

    private final Map<Integer, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    public TaskRepository() {
        add("Esplorare il framework MVC");
        add("Scrivere una guida");
    }

    public Task add(String title) {
        Task task = new Task(nextId.getAndIncrement(), title, false, LocalDateTime.now());
        tasks.put(task.id(), task);
        return task;
    }

    public List<Task> findAll() {
        return tasks.values().stream()
                .sorted(Comparator.comparingInt(Task::id))
                .toList();
    }

    public List<Task> search(String query) {
        String needle = query == null ? "" : query.toLowerCase();
        return findAll().stream()
                .filter(task -> task.title().toLowerCase().contains(needle))
                .toList();
    }

    public Optional<Task> find(int id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public boolean toggle(int id) {
        return tasks.computeIfPresent(id, (key, task) -> task.toggled()) != null;
    }

    public boolean delete(int id) {
        return tasks.remove(id) != null;
    }

    public long pendingCount() {
        return tasks.values().stream().filter(task -> !task.done()).count();
    }
}
