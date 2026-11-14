package kalenderanwendung.domaenen.test;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TestRepository extends JpaRepository<TestEntity, Integer> {
    TestEntity findByName(String name);

    @Query(value = "SELECT * " +
                    "FROM test " +
                    "WHERE favorite_color = :favoriteColor",
                    nativeQuery = true)
    TestEntity findByFavoriteColor(@Param("favoriteColor") String color);
}
