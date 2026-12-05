package repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import exception.TaskNotFoundException;
import model.entity.Task;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class TaskRepository {
    private final EntityManager entityManager;

    @Inject
    public TaskRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Task.class, id));
    }

    public List<Task> findAll() {
        return entityManager
            .createQuery("select t from Task t order by t.id", Task.class)
            .getResultList();
    }

    public List<Task> findAllById(List<Long> ids) {
        Objects.requireNonNull(ids, "ids must not be null!");
        if (ids.isEmpty()) return List.of();

        return entityManager
                .createQuery("select t from Task t where t.id in :ids", Task.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    public void create(Task task) {
        Objects.requireNonNull(task, "task must not be null!");
        entityManager.persist(task);
    }

    public void createAll(List<Task> tasks) {
        Objects.requireNonNull(tasks, "tasks must not be null!");
        for (Task task : tasks) {
            create(task);
        }
    }

    public void delete(Task task) {
        entityManager.remove(task);
    }
}