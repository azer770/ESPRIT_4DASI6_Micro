package com.vendo.reclamation_service.category;

import com.vendo.reclamation_service.reclamation.Priority;
import jakarta.persistence.*;

@Entity
@Table(name = "reclamation_categories")
public class ReclamationCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 255)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority defaultPriority = Priority.MEDIUM;

    @Column(nullable = false)
    private int slaHours = 48;

    @Column(nullable = false)
    private boolean active = true;

    public ReclamationCategory() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Priority getDefaultPriority() { return defaultPriority; }
    public void setDefaultPriority(Priority defaultPriority) { this.defaultPriority = defaultPriority; }

    public int getSlaHours() { return slaHours; }
    public void setSlaHours(int slaHours) { this.slaHours = slaHours; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
