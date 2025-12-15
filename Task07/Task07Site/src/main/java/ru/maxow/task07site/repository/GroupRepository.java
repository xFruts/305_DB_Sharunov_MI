package ru.maxow.task07site.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.maxow.task07site.entity.Group;

import java.util.List;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {
  @Query("SELECT DISTINCT g FROM Group g WHERE g.graduationYear >= ?1 ORDER BY g.groupNumber")
  List<Group> findActiveGroups(Integer currentYear);

  boolean existsByGroupNumber(String groupNumber);
}
