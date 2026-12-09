package be.winx.lms_backend.codelab.domain;

import be.winx.lms_backend.submodule.domain.ModuleSubmoduleId;
import be.winx.lms_backend.submodule.domain.Submodule;
import jakarta.persistence.*;

@Entity
@Table(name = "submodule_codelabs")
public class SubmoduleCodelab {

    @EmbeddedId
    private ModuleSubmoduleId id;

    @MapsId("submoduleId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submodule_id")
    private Submodule submodule;

    @MapsId("codelabId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codelab_id")
    private Codelab codelab;

    @Column(nullable = false)
    private int position;

    public SubmoduleCodelab() {
    }

    public SubmoduleCodelab(Submodule submodule, Codelab codelab, int position) {
        this.submodule = submodule;
        this.codelab = codelab;
        this.position = position;
    }

    public ModuleSubmoduleId getId() {
        return id;
    }

    public Submodule getSubmodule() {
        return submodule;
    }

    public Codelab getCodelab() {
        return codelab;
    }

    public int getPosition() {
        return position;
    }
}
