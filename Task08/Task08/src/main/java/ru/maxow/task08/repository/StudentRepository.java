package ru.maxow.task08.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.maxow.task08.entity.Student;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findAllByOrderByGroup_CodeAscLastNameAsc();

    List<Student> findByGroup_CodeOrderByLastNameAsc(String code);
}

