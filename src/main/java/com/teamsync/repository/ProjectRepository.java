package com.teamsync.repository;

import com.teamsync.entity.Project;
import com.teamsync.entity.User;
import com.teamsync.entity.Workspace;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID>, JpaSpecificationExecutor<Project> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Project p where p.id = :id")
    Optional<Project> findForUpdate(@Param("id") UUID id);

    List<Project> findByWorkspace(Workspace workspace);
    List<Project> findByWorkspaceIn(Set<Workspace> workspaces);
    List<Project> findByWorkspaceInAndDeadlineBetween(Set<Workspace> workspaces, LocalDate start, LocalDate end);
    long countByWorkspace(Workspace workspace);
    List<Project> findByManager(User manager);
}
