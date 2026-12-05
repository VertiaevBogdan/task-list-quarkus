package repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import exception.TaskNotFoundException;
import model.entity.Task;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

/**
 * Доступ к задачам через {@link EntityManager}.
 *
 * <p>Транзакций не открывает: методы записи должны вызываться внутри транзакции
 * вызывающего кода (см. {@code TaskService}), иначе будет {@code TransactionRequiredException}.
 * Чтение без транзакции тоже запрещено настройкой {@code request-scoped.enabled=false}.
 */
@ApplicationScoped
public class TaskRepository {
    private final EntityManager entityManager;

    @Inject
    public TaskRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Ищет задачу по идентификатору. Если задача уже загружена в текущем
     * persistence context, SQL-запрос не выполняется.
     *
     * @param id идентификатор задачи; не {@code null}
     * @return найденная managed-задача или пустой {@link Optional}
     */
    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Task.class, id));
    }

    /**
     * @return все задачи, отсортированные по {@code id} по возрастанию
     */
    public List<Task> findAll() {
        return entityManager
            .createQuery("select t from Task t order by t.id", Task.class)
            .getResultList();
    }

    /**
     * Загружает задачи по списку идентификаторов одним запросом.
     * Найденные задачи становятся managed в текущем persistence context.
     *
     * @param ids идентификаторы задач; не {@code null}
     * @return найденные задачи, отсортированные по {@code id}; несуществующие id пропускаются.
     *         Для пустого списка возвращает пустой список без запроса к БД
     * @throws NullPointerException если {@code ids} равен {@code null}
     */
    public List<Task> findAllById(List<Long> ids) {
        Objects.requireNonNull(ids, "ids must not be null!");
        if (ids.isEmpty()) return List.of();

        return entityManager
                .createQuery("select t from Task t where t.id in :ids order by t.id", Task.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    /**
     * Сохраняет новую задачу. Переданный объект становится managed, и сразу после
     * вызова у него заполнены {@code id} (INSERT выполняется немедленно из-за
     * {@code GenerationType.IDENTITY}) и {@code createdAt}.
     *
     * <p>Только для новых сущностей: для detached-сущности Hibernate бросит исключение.
     *
     * @param task новая задача без {@code id}; не {@code null}
     * @throws NullPointerException если {@code task} равен {@code null}
     */
    public void create(Task task) {
        Objects.requireNonNull(task, "task must not be null!");
        entityManager.persist(task);
    }

    /**
     * Сохраняет несколько новых задач, вызывая {@link #create(Task)} для каждой.
     * Атомарность обеспечивает транзакция вызывающего кода.
     *
     * @param tasks новые задачи; не {@code null}
     * @throws NullPointerException если список или любой его элемент равен {@code null}
     */
    public void createAll(List<Task> tasks) {
        Objects.requireNonNull(tasks, "tasks must not be null!");
        for (Task task : tasks) {
            create(task);
        }
    }

    /**
     * Помечает задачу на удаление. SQL {@code DELETE} выполняется при flush,
     * обычно при коммите транзакции.
     *
     * @param task managed-задача, загруженная в текущей транзакции
     * @throws IllegalArgumentException если задача не managed (например, detached или {@code null})
     */
    public void delete(Task task) {
        entityManager.remove(task);
    }
}