package at.mci.newsmap.importer.data.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "author")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String fullName;

    @Column(length = 50)
    private String firstName;

    @Column(length = 50)
    private String lastName;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @ManyToMany(mappedBy = "authors")
    private List<Article> articles = new ArrayList<>();

    public void addArticle(Article article) {
        this.articles.add(article);
        article.getAuthors().add(this);
    }

    public Author(String fullName, String firstName, String lastName) {
        this.fullName = fullName;
        this.firstName = firstName;
        this.lastName = lastName;
    }
    
}