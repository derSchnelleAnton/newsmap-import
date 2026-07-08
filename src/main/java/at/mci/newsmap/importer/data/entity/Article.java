package at.mci.newsmap.importer.data.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import at.mci.newsmap.importer.data.entity.location.Location;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.persistence.CascadeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Entity
@Table(name = "article")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_imported")
    private Instant importedAt;

    @Column(nullable = false, unique = true, length = 512)
    @NotNull(message = "URL must not be null!")
    private String url;

    private String headline;

    @Column(name = "date_published")
    private Instant publishedAt;

    @Column(length = 512)
    private String summary;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @Builder.Default
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "article_location",
        joinColumns = @JoinColumn(name = "article_id"),
        inverseJoinColumns = @JoinColumn(name = "location_id")
    )
    private List<Location> locations = new ArrayList<>();

    @Builder.Default
    @ManyToMany
    @JoinTable(
        name = "article_author",
        joinColumns = @JoinColumn(name = "article_id"),
        inverseJoinColumns = @JoinColumn(name = "author_id")
    )
    private List<Author> authors = new ArrayList<>();

    @Builder.Default
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "article_category",
        joinColumns = @JoinColumn(name = "article_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private List<Category> categories = new ArrayList<>();

    @Builder.Default
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    @JoinTable(
        name = "article_tag",
        joinColumns = @JoinColumn(name = "article_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private List<Tag> tags = new ArrayList<>();

    @Builder.Default
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    @JoinTable(
        name = "article_topic",
        joinColumns = @JoinColumn(name = "article_id"),
        inverseJoinColumns = @JoinColumn(name = "topic_id")
    )
    private List<Topic> topics = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "article_type_id")
    private ArticleType articleType;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "source_id")
    private Source source;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "language_id")
    private Language language;

    public void setArticleType(@NonNull ArticleType articleType) {
        this.articleType = articleType;
        articleType.getArticles().add(this);
    }

    public void setSource(Source source) {
        this.source = source;
        source.getArticles().add(this);
    }

    public void setLanguage(Language language) {
        this.language = language;
        language.getArticles().add(this);
    }

    public void addLocation(Location location) {
        this.locations.add(location);
        location.getArticles().add(this);
    }

    public void addAuthor(@NonNull Author author) {
        this.authors.add(author);
        author.getArticles().add(this);
    }

    public void addCategory(@NonNull Category category) {
        this.categories.add(category);
        category.getArticles().add(this);
    }
    
    public void addTag(Tag tag) {
        this.tags.add(tag);
        tag.getArticles().add(this);
    }

    public void addTopic(Topic topic) {
        this.topics.add(topic);
        topic.getArticles().add(this);

        Instant firstArticle = topic.getFirstArticleAt();
        Instant latestArticle = topic.getLatestArticleAt();

        if (publishedAt != null) {
            if (firstArticle == null || publishedAt.isBefore(firstArticle)) {
                topic.setFirstArticleAt(publishedAt);
            }   
            if (latestArticle == null || publishedAt.isAfter(latestArticle)) {
                topic.setLatestArticleAt(publishedAt);
            }
        }

    }

}
