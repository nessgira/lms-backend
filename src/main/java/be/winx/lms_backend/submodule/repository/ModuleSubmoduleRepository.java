package be.winx.lms_backend.submodule.repository;

import be.winx.lms_backend.submodule.domain.ModuleSubmodule;
import be.winx.lms_backend.submodule.domain.ModuleSubmoduleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface ModuleSubmoduleRepository extends JpaRepository<ModuleSubmodule, ModuleSubmoduleId> {

    @Query("""
            select coalesce(max(ms.position) + 1, 0)
            from ModuleSubmodule ms
            where ms.module.id = :moduleId
            """)
    int findNextPositionForModule(UUID moduleId);
}
