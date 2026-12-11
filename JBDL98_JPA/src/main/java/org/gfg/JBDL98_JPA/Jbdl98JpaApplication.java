package org.gfg.JBDL98_JPA;

import org.gfg.JBDL98_JPA.model.Laptop;
import org.gfg.JBDL98_JPA.model.Student;
import org.gfg.JBDL98_JPA.repository.EmployeeRepository;
import org.gfg.JBDL98_JPA.repository.LaptopRepository;
import org.gfg.JBDL98_JPA.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@SpringBootApplication
public class Jbdl98JpaApplication implements CommandLineRunner {


	@Autowired
	StudentRepository studentRepository;

	@Autowired
	LaptopRepository laptopRepository;


	@Autowired
	EmployeeRepository employeeRepository;

	public static void main(String[] args) {
		SpringApplication.run(Jbdl98JpaApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {

//		Student student = new Student();
//		student.setName("Reeva");
//		student.setEmail("reeva@gmail.com");
////
//		studentRepository.save(student);

//		Student student = studentRepository.findById(2).get();
//
//		System.out.println(student);

//		Student student = studentRepository.findById(2).get();
//
//		student.setEmail("reevagautam@gmail.com");
//
//		studentRepository.save(student);


//		studentRepository.deleteById(2);

//		Student student = studentRepository.findByName("Reeva");
//
//		System.out.println(student);

//		Student student = studentRepository.findByEmail("reeva@gmail.com");
//
//		System.out.println(student);

//		Student student = studentRepository.findByNameAndEmail("Reev","reeva@gmail.com");
//
//		System.out.println(student);

//		List<Student> list = studentRepository.findDistinctByEmail("reeva@gmail.com");
//
//		System.out.println(list);

//		List<Student> student = studentRepository.findByNameOrEmail("Robin","reeva@gmail.com");
//
//		System.out.println(student);


//		List<Student> list = studentRepository.findByNameStartingWith("Re");
//
//		System.out.println(list);


//		List<Student> student = studentRepository.findByNameQuery("Reeva");
//
//		System.out.println(student);

//		Student student = studentRepository.findByNameEmailQuery("Reeva","reeva@gmail.com");
//
//		System.out.println(student);


//		int rows = studentRepository.updateEmail("reevasingh@gmail.com",1);
//
//		System.out.println("Rows: "+rows);


		Laptop HP = new Laptop();
		HP.setModel("HP");
		HP.setName("Notebook");

		Laptop DELL = new Laptop();
		DELL.setModel("DELL");
		DELL.setName("Vostro");

		Laptop LENOVO = new Laptop();
		LENOVO.setModel("LENOVO");
		LENOVO.setName("Notebook");



	}
}
