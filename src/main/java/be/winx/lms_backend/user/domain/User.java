package be.winx.lms_backend.user.domain;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID keycloakId;

    @Column(nullable = false, unique = true)
    private String userName;

    @Column(nullable = false)
    private String displayName;

    @Column(nullable = false, unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    private Role role;

    private User() {
    }

    public User(UUID keycloakId, String userName, String displayName, String email, Role role) {
        this.keycloakId = keycloakId;
        this.userName = userName;
        this.displayName = displayName;
        this.email = email;
        this.role = role;
    }

    public UUID getId() {
        return id;
    }

    public UUID getKeycloakId() {
        return keycloakId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getUserName() {
        return userName;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public boolean hasRole(Role role) {
        return role == this.role;
    }
}
