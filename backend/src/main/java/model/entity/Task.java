package model.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;
import lombok.Builder;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Задача пользователя (таблица {@code tasks}).
 *
 * <p>Схемой таблицы управляет Liquibase ({@code db/main-changelog.xml}); Hibernate
 * только сверяет маппинг при старте ({@code schema-management.strategy=validate}).
 * Атрибуты {@code length}/{@code nullable} в {@link Column} в рантайме не проверяются.
 *
 * <p>Конструктор без аргументов нужен JPA и закрыт для прикладного кода;
 * новые задачи создаются через {@code Task.builder()} (генерирует Lombok).
 */
@Entity
@Table(name="TASKS")
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Getter
public class Task {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Column(name = "TASK_TITLE", length = 100)
    private String title;

    @Setter
    @Column(name = "TEXT", nullable = false)
    private String text;

    @Setter
    @Column(name = "STATUS", nullable = false)
    private boolean status = false;

    /** Заполняется Hibernate при INSERT, далее не меняется. */
    @CreationTimestamp
    @Column (name = "CREATED_AT", nullable = false, updatable = false)
    private Instant createdAt;

    /** Обновляется Hibernate при каждом INSERT и UPDATE. */
    @UpdateTimestamp
    @Column(name = "UPDATED_AT", nullable = true)
    private Instant updatedAt;

    /** Срок выполнения, задаётся пользователем; может быть {@code null}. */
    @Setter
    @Column(name = "DUE_DATE")
    private LocalDate dueDate;

    /**
     * Конструктор для builder'а. {@code id} и временные метки задаёт Hibernate.
     *
     * @param title   заголовок; может быть {@code null}
     * @param text    текст задачи
     * @param status  признак выполнения
     * @param dueDate срок выполнения; может быть {@code null}
     */
    @Builder
    public Task(String title, String text, boolean status, LocalDate dueDate){
        this.title = title;
        this.text = text;
        this.status = status;
        this.dueDate = dueDate;
    }
}
