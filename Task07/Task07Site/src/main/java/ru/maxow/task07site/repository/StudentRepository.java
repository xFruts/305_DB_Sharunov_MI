package ru.maxow.task07site.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.maxow.task07site.entity.Student;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
  @Query("SELECT s FROM Student s JOIN s.group g " +
      "WHERE g.graduationYear >= ?1 " +
      "AND (?2 IS NULL OR g.groupNumber = ?2) " +
      "ORDER BY g.groupNumber, s.fullName")
  List<Student> findStudentsByActiveGroups(Integer currentYear, String groupNumber);
}
