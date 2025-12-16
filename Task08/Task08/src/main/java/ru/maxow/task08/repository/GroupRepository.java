package ru.maxow.task08.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.maxow.task08.entity.Group;

import java.util.List;
import java.util.Optional;

public interface GroupRepository extends JpaRepository<Group, Long> {

    Optional<Group> findByCode(String code);

    List<Group> findAllByOrderByCodeAsc();
}
