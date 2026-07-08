package at.mci.newsmap.importer.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import at.mci.newsmap.importer.data.entity.Author;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    Author findByLastName(String lastName);

    Author findByFirstName(String firstName);

    Author findByFullName(String fullName);

}
