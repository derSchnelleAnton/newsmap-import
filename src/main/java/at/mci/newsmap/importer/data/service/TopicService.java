package at.mci.newsmap.importer.data.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.validation.annotation.Validated;

import at.mci.newsmap.importer.data.entity.Topic;
import at.mci.newsmap.importer.data.repository.TopicRepository;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@Service
@Validated
public class TopicService {

    private TopicRepository topicRepository;

    @Autowired
    public TopicService(TopicRepository topicRepository) {
        this.topicRepository = topicRepository;
    }

    @Transactional(rollbackOn = Exception.class)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    public Topic save(@Valid Topic topic) {
        return topicRepository.save(topic);
    }

    @Transactional(rollbackOn = Exception.class)
    @org.springframework.transaction.annotation.Transactional(isolation = Isolation.SERIALIZABLE)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    public Topic saveOrGetExisting(@Valid Topic topic) {
		Topic existing = null;
		if (topic.getId() == null) {
			existing = topicRepository.findByName(topic.getName());
		} else {
			existing = topicRepository.getReferenceById(topic.getId());
		}

		if (existing != null) {
			return existing;
		}
        return topicRepository.save(topic);
    }

    public List<Topic> findAll() {
        return topicRepository.findAll();
    }
}