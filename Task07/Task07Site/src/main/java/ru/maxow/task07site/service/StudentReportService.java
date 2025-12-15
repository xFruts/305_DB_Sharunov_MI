package ru.maxow.task07site.service;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.maxow.task07site.entity.Group;
import ru.maxow.task07site.entity.Student;
import ru.maxow.task07site.repository.GroupRepository;
import ru.maxow.task07site.repository.StudentRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StudentReportService {

  GroupRepository groupRepository;
  StudentRepository studentRepository;

  public List<Group> getActiveGroups(Integer currentYear) {
    return groupRepository.findActiveGroups(currentYear);
  }

  public List<Student> getStudentsByGroup(Integer currentYear, String groupNumber) {
    return studentRepository.findStudentsByActiveGroups(currentYear, groupNumber);
  }

  public boolean groupExists(String groupNumber) {
    return groupRepository.existsByGroupNumber(groupNumber);
  }

}
