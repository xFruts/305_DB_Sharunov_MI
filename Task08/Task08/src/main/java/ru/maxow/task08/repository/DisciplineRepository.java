package ru.maxow.task08.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.maxow.task08.entity.Discipline;

import java.util.List;

public interface DisciplineRepository extends JpaRepository<Discipline, Long> {

    List<Discipline> findByProgramAndCourseOrderByNameAsc(String program, Integer course);
}

