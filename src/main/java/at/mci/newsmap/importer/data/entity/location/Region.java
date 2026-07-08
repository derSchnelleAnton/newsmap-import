package at.mci.newsmap.importer.data.entity.location;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "region")
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public class Region extends Location {

    public Region(String name) {
        super(name);
    }
}