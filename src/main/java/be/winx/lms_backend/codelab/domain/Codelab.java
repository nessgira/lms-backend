package be.winx.lms_backend.codelab.domain;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "codelabs")
public class Codelab {

    @Id@GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column
    private String url;

    public Codelab() {
    }

    public Codelab(String name, String description, String url) {
        this.name = name;
        this.description = description;
        this.url = url;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getUrl() {
        return url;
    }
}
