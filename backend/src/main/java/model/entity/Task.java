package model.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;
import lombok.Builder;

import java.time.Instant;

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

    @CreationTimestamp
    @Column (name = "CREATED_AT", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "UPDATED_AT", nullable = true)
    private Instant updatedAt;

    @Builder
    public Task(String title, String text, boolean status){
        this.title = title;
        this.text = text;
        this.status = status;
    }
}
