package ru.maxow.task07site.controller;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.maxow.task07site.entity.Group;
import ru.maxow.task07site.entity.Student;
import ru.maxow.task07site.service.StudentReportService;

import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StudentController {

  StudentReportService studentReportService;
  Integer currentYear = Year.now().getValue();

  @GetMapping
  public String showStudentReport(
      @RequestParam(required = false, defaultValue = "") String groupNumber,
      Model model
  ) {
    List<Group> activeGroups = studentReportService.getActiveGroups(currentYear);

    List<Student> students = studentReportService.getStudentsByGroup(
        currentYear,
        groupNumber.isEmpty() ? null : groupNumber
    );

    prepareModelAttributes(model, activeGroups, students, groupNumber);

    return "index";
  }

  private void prepareModelAttributes(Model model, List<Group> groups,
                                      List<Student> students, String selectedGroup) {
    Map<String, String> groupOptions = groups.stream()
        .collect(Collectors.toMap(
            Group::getGroupNumber,
            g -> g.getGroupNumber() + " - " + g.getDirection()
        ));

    String pageTitle = selectedGroup.isEmpty() ?
        "Все студенты" :
        "Студенты" + selectedGroup + " группы";

    String countInfo = students.isEmpty() ?
        "Студенты не найдены" :
        "Найдено " + students.size() + " студентов";

    model.addAttribute("pageTitle", pageTitle);
    model.addAttribute("groupOptions", groupOptions);
    model.addAttribute("selectedGroup", selectedGroup);
    model.addAttribute("students", students);
    model.addAttribute("countInfo", countInfo);
    model.addAttribute("currentYear", currentYear);
  }

}
