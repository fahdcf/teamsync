package com.teamsync.entity;

import com.teamsync.enums.ProjectStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "projects")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ProjectStatus status = ProjectStatus.PLANNING;

    private LocalDate deadline;

    @Column(nullable = false)
    @Builder.Default
    private int progress = 0;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workspace_id", nullable = false)
    private Workspace workspace;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private User manager;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Project copyForDuplication() {
        String suffix = " Copy";
        int end = Math.min(title.length(), 120 - suffix.length());
        if (end < title.length() && Character.isHighSurrogate(title.charAt(end - 1))) {
            end--;
        }
        return Project.builder()
                .title(title.substring(0, end) + suffix)
                .description(description)
                .workspace(workspace)
                .build();
    }

    public String taskIdentifier(long number) {
        String prefix = title.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
        if (prefix.length() >= 3) {
            prefix = prefix.substring(0, 3);
        } else {
            prefix = String.format("%-3s", prefix).replace(' ', 'X');
        }
        return prefix + "-" + number;
    }
}
