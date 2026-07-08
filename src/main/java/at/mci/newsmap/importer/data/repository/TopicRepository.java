package at.mci.newsmap.importer.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import at.mci.newsmap.importer.data.entity.Topic;
import jakarta.persistence.LockModeType;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Topic findByName(String name);
    
}
