
package net.etfbl.Project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import net.etfbl.Project.model.Student;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Student findByUserId(Long userId);

}
