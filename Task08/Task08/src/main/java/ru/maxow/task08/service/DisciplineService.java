package ru.maxow.task08.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.maxow.task08.entity.Discipline;
import ru.maxow.task08.repository.DisciplineRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisciplineService {

    private final DisciplineRepository disciplineRepository;

    public List<Discipline> findByProgramAndCourse(String program, int course) {
        return disciplineRepository.findByProgramAndCourseOrderByNameAsc(program, course);
    }

    public List<Discipline> findAll() {
        return disciplineRepository.findAll();
    }

    public Discipline getById(Long id) {
        return disciplineRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Discipline not found: " + id));
    }

    @Transactional
    public Discipline save(Discipline discipline) {
        return disciplineRepository.save(discipline);
    }

    @Transactional
    public void delete(Long id) {
        disciplineRepository.deleteById(id);
    }
}

