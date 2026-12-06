package org.katyshevtseva.fictionfusion.core.films.model;

import com.katyshevtseva.hibernate5.HasId;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.BatchSize;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Set;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Actor implements HasId {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long kpId;

    private String photoUrl;

    private String name;

    private String enName;

    @Transient
    private Boolean hasLoadedPhoto;

    @OneToMany(mappedBy = "actor", fetch = FetchType.LAZY)
    @BatchSize(size = 100)
    private Set<Role> roles;

    @Override
    public String toString() {
        return name;
    }

    public String getNameNonNull() {
        return name == null ? enName : name;
    }

    public int getNumOfRoles() {
        return roles.size();
    }
}
