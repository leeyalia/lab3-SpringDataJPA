package se.iths.yaping.lab3springdatajpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.iths.yaping.lab3springdatajpa.model.Person;

public interface PersonRepository extends JpaRepository<Person, Integer> {

}
