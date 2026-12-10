package be.winx.lms_backend.submodule.domain;

import be.winx.lms_backend.module.domain.LearningModule;
import jakarta.persistence.*;

/**
 * The link between a {@link LearningModule} and a {@link Submodule}.
 * <p>
 * The position of the submodule is stored here, on the link, because the same submodule can have a
 * different position in every module it belongs to (see docs/domain-rules.md §3).
 */
@Entity
@Table(name = "module_submodules")
public class ModuleSubmodule {

    @EmbeddedId
    private ModuleSubmoduleId id;

    @MapsId("moduleId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "module_id")
    private LearningModule module;

    @MapsId("submoduleId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submodule_id")
    private Submodule submodule;

    @Column(nullable = false)
    private int position;

    protected ModuleSubmodule() {
    }

    public ModuleSubmodule(LearningModule module, Submodule submodule, int position) {
        this.id = new ModuleSubmoduleId(module.getId(), submodule.getId());
        this.module = module;
        this.submodule = submodule;
        this.position = position;
    }

    public ModuleSubmoduleId getId() {
        return id;
    }

    public LearningModule getModule() {
        return module;
    }

    public Submodule getSubmodule() {
        return submodule;
    }

    public int getPosition() {
        return position;
    }
}
