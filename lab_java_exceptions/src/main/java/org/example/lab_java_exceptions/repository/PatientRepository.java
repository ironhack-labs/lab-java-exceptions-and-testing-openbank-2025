package org.example.lab_java_exceptions.repository;

import org.example.lab_java_exceptions.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    List<Patient> findByAdmittedByDepartment(String department);
    List<Patient> findByAdmittedByStatus(String status);
    List<Patient> findByDateOfBirthBetween(LocalDate start, LocalDate end);
}
