package at.mci.newsmap.importer.data.entity.location;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "country")
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public class Country extends Location {

    public Country(String name) {
        super(name);
    }
    
}