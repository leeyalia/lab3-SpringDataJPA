package se.iths.yaping.lab3springdatajpa;

import jakarta.transaction.Transactional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import se.iths.yaping.lab3springdatajpa.model.Person;
import se.iths.yaping.lab3springdatajpa.model.Task;
import se.iths.yaping.lab3springdatajpa.repository.PersonRepository;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@SpringBootApplication
public class Main implements CommandLineRunner {
    private final PersonRepository personRepository;
    private final Scanner scanner = new Scanner(System.in);

    public Main(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Override
    @Transactional
    public void run(String... args) {
        boolean running = true;
        while (running) {
            IO.println("\n1.Create a new person");
            IO.println("2.Show all people");
            IO.println("3.Add a task to a person");
            IO.println("4.Show a person");
            IO.println("5.Delete a person");
            IO.println("0.Exit");
            IO.print("Choose: ");

            String option = scanner.nextLine().trim();
            switch (option) {
                case "1" -> createPerson();
                case "2" -> showAllPeople();
                case "3" -> addTask();
                case "4" -> showPerson();
                case "5" -> deletePerson();
                case "0" -> running = false;
                default -> IO.println("Invalid option.");
            }
        }
    }

    private void createPerson() {
        IO.print("First name: ");
        String firstName = scanner.nextLine();
        IO.print("Last name: ");
        String lastName = scanner.nextLine();
        IO.print("Income: ");
        String incomeText = scanner.nextLine();
        IO.print("Date of birth (yyyy-mm-dd): ");
        String dobText = scanner.nextLine();

        try {
            Double income = Double.parseDouble(incomeText);
            LocalDate dob = LocalDate.parse(dobText);
            personRepository.save(new Person(firstName, lastName, dob, income));
            IO.println("Person saved.");
        } catch (NumberFormatException | DateTimeParseException e) {
            IO.println("Invalid input, person not saved.");
        }
    }

    private void showAllPeople() {
        List<Person> persons = personRepository.findAll();
        if (persons.isEmpty()) {
            IO.println("No persons in the database.");
        }
        for (Person p : persons) {
            IO.println(p);
        }
    }

    private void addTask() {
        Integer id = readId("Person id: ");
        if (id == null) return;

        Optional<Person> found = personRepository.findById(id);
        if (found.isEmpty()) {
            System.out.println("No person with id " + id + ".");
            return;
        }

        System.out.print("Task title: ");
        String title = scanner.nextLine();

        Person person = found.get();
        person.addTask(new Task(title));
        personRepository.save(person);
        System.out.println("Task added.");
    }

    private void showPerson() {
        Integer id = readId("Person id: ");
        if (id == null) return;

        personRepository.findById(id).ifPresentOrElse(p -> {
            System.out.println(p);
            List<Task> tasks = p.getTasks();
            if (tasks.isEmpty()) {
                System.out.println("  No tasks.");
            }
            for (Task t : tasks) {
                System.out.println("  - " + t.getTitle());
            }
        }, () -> System.out.println("No person with id " + id + "."));
    }

    private void deletePerson() {
        Integer id = readId("Person id: ");
        if (id == null) return;

        Optional<Person> found = personRepository.findById(id);
        if (found.isEmpty()) {
            System.out.println("No person with id " + id + ".");
            return;
        }

        personRepository.delete(found.get());
        System.out.println("Person and their tasks deleted.");
    }

    private Integer readId(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid id.");
            return null;
        }
    }

}
