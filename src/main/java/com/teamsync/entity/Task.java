package com.teamsync.entity;

import java.util.HashSet;
import java.util.Set;
import com.teamsync.enums.TaskPriority;
import com.teamsync.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tasks")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task {
    public static final int MAX_TITLE_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column
    private String taskIdentifier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TaskPriority priority = TaskPriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TaskStatus status = TaskStatus.TODO;

    private Integer position;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "task_dependencies",
            joinColumns = @JoinColumn(name = "task_id"),
            inverseJoinColumns = @JoinColumn(name = "depends_on_id")
    )
    @Builder.Default
    private Set<Task> dependencies = new HashSet<>();

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    @Builder.Default
    private List<Subtask> subtasks = new ArrayList<>();

    private LocalDate dueDate;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Task copyForDuplication() {
        String suffix = " copy";
        int titleEnd = Math.min(title.length(), MAX_TITLE_LENGTH - suffix.length());
        if (titleEnd < title.length() && Character.isHighSurrogate(title.charAt(titleEnd - 1))) {
            titleEnd--;
        }
        Task copy = Task.builder()
                .title(title.substring(0, titleEnd) + suffix)
                .description(description)
                .priority(priority)
                .project(project)
                .status(TaskStatus.TODO)
                .build();

        for (Subtask subtask : subtasks) {
            copy.getSubtasks().add(Subtask.builder().title(subtask.getTitle()).task(copy).completed(false).build());
        }
        return copy;
    }
}
