package kalenderanwendung.domaenen.test;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TestRepository extends JpaRepository<TestEntity, Integer> {
    TestEntity findByName(String name);

    // Beispiel Query: für Transaktionen gibt es die Annotation @Transactional
    //TODO für Beide -> @Transactional @ModiFying anschauen!!
    @Query(value = "SELECT * " +
                    "FROM test " +
                    "WHERE favorite_color = :favoriteColor",
                    nativeQuery = true)
    TestEntity findByFavoriteColor(@Param("favoriteColor") String color);




}
