package repository;

import java.util.Optional;
import model.entity.Task;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class TaskRepository {
    private final EntityManager entit`yManager;

    @Inject
    public TaskRepository(EntityManager entityManager){
        this.entityManager = entityManager;
    }

    public Optional<Task> findById(Long id){
        return Optional.ofNullable(entityManager.find(Task.class, id));
    }



    public Optional<Task> findAll(List<Task>){
        return Optional.ofNullable(entityManager.)
    }

}