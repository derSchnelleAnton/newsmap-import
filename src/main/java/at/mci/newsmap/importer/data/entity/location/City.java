package at.mci.newsmap.importer.data.entity.location;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Data
@Table(name = "city")
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public class City extends Location {

    public City(String name) {
        super(name);
    }

}