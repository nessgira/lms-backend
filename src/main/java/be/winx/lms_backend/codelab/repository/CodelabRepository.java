package be.winx.lms_backend.codelab.repository;

import be.winx.lms_backend.codelab.domain.Codelab;
import be.winx.lms_backend.submodule.domain.Submodule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface CodelabRepository extends JpaRepository<Codelab, UUID> {
    List<Codelab> findAllByOrderByNameAsc();

    @Query("""
            select sc.codelab
            from SubmoduleCodelab sc
            where sc.codelab.id = :submoduleId
            order by sc.position
            """)
    List<Codelab> findAllBySubmoduleIdOrderByPosition(UUID submoduleId);
}
