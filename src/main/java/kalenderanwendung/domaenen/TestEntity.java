package kalenderanwendung.domaenen;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GenerationType;

@Entity
@Table(name = "test")
public class TestEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String favoriteColor;

    //Wird für Jpa Benötigt
    public TestEntity() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFavoriteColor() { return favoriteColor; }
    public void setFavoriteColor(String favoriteColor) { this.favoriteColor = favoriteColor; }

    @Override
    public String toString() {
        return "TestEntity{" +
                "favoriteColor='" + favoriteColor + '\'' +
                ", name='" + name + '\'' +
                ", id=" + id +
                '}';
    }
}
