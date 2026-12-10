package be.winx.lms_backend.codelab.domain;

import be.winx.lms_backend.submodule.domain.Submodule;
import jakarta.persistence.*;

@Entity
@Table(name = "submodule_codelabs")
public class SubmoduleCodelab {

    @EmbeddedId
    private SubmoduleCodelabId id;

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

    protected SubmoduleCodelab() {
    }

    public SubmoduleCodelab(Submodule submodule, Codelab codelab, int position) {
        this.id = new SubmoduleCodelabId(submodule.getId(), codelab.getId());
        this.submodule = submodule;
        this.codelab = codelab;
        this.position = position;
    }

    public SubmoduleCodelabId getId() {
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
