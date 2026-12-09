package be.winx.lms_backend.codelab.repository;

import be.winx.lms_backend.codelab.domain.SubmoduleCodelab;
import be.winx.lms_backend.codelab.domain.SubmoduleCodelabId;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;


public interface SubmoduleCodelabRepository extends JpaRepository<SubmoduleCodelab, SubmoduleCodelabId> {
    @Query("""
            select coalesce(max(sc.position) + 1, 0)
            from SubmoduleCodelab sc
            where sc.submodule.id = :submoduleId
            """)
    int findNextPositionForSubmodule(@Nullable UUID submoduleId);
}
