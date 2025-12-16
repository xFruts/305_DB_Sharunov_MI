package ru.maxow.task08.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.maxow.task08.entity.Discipline;
import ru.maxow.task08.entity.Exam;
import ru.maxow.task08.entity.Group;
import ru.maxow.task08.entity.Student;
import ru.maxow.task08.repository.DisciplineRepository;
import ru.maxow.task08.repository.ExamRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExamService {

    private final ExamRepository examRepository;
    private final DisciplineRepository disciplineRepository;

    public List<Exam> getExamsByStudent(Long studentId) {
        return examRepository.findByStudentIdOrderByExamDateDesc(studentId);
    }

    @Transactional
    public Exam save(Exam exam) {
        return examRepository.save(exam);
    }

    @Transactional
    public void delete(Long id) {
        examRepository.deleteById(id);
    }

    public List<Discipline> getAllowedDisciplinesForExam(Student student, LocalDate examDate) {
        Group group = student.getGroup();
        int examYear = examDate.getYear();
        int course = examYear - group.getStartYear() + 1;
        if (course < 1) {
            course = 1;
        }
        return disciplineRepository.findByProgramAndCourseOrderByNameAsc(group.getProgram(), course);
    }
}

