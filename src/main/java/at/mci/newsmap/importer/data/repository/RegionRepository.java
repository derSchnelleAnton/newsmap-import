package at.mci.newsmap.importer.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import at.mci.newsmap.importer.data.entity.location.Region;

@Repository
public interface RegionRepository extends JpaRepository<Region, Long> {

    public Region findByName(String name);

}
