package at.mci.newsmap.importer.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import at.mci.newsmap.importer.data.entity.location.City;

@Repository
public interface CityRepository extends JpaRepository<City, Long> {

    public City findByName(String name);

}
