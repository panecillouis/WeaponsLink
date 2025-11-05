
package com.weaponslink.repo;
import com.weaponslink.model.Profile;
import org.springframework.data.jpa.repository.*;import org.springframework.data.repository.query.Param;
import java.util.*;
public interface ProfileRepository extends JpaRepository<Profile,String>{
  @EntityGraph(attributePaths={"skills"}) @Override List<Profile> findAll();
  @EntityGraph(attributePaths={"skills"}) @Query("""
SELECT DISTINCT p FROM Profile p LEFT JOIN p.skills s
WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%'))
OR LOWER(p.title) LIKE LOWER(CONCAT('%', :q, '%'))
OR LOWER(p.department) LIKE LOWER(CONCAT('%', :q, '%'))
OR LOWER(p.location) LIKE LOWER(CONCAT('%', :q, '%'))
OR LOWER(p.handle) LIKE LOWER(CONCAT('%', :q, '%'))
OR LOWER(s) LIKE LOWER(CONCAT('%', :q, '%'))
""") List<Profile> search(@Param("q") String q);
  @EntityGraph(attributePaths={"skills","links","clues","connections"}) @Query("select p from Profile p where p.id = :id") Optional<Profile> findWithAllById(@Param("id") String id);
}
