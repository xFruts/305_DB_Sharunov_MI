package ru.maxow.task08.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.maxow.task08.entity.Exam;

import java.util.List;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    List<Exam> findByStudentIdOrderByExamDateDesc(Long studentId);
}

