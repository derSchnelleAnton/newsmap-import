package at.mci.newsmap.importer.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import at.mci.newsmap.importer.data.entity.location.Country;

@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {

    public Country findByName(String name);

}
